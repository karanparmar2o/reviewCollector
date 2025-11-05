package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.client.CompanyAnalysisClient;
import com.ReviewCollector.reviewCollector.model.*;
import com.ReviewCollector.reviewCollector.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyAnalysisService {
    private final CompanyRepository companyRepository;
    private final ReviewRepository reviewRepository;
    private final CompanyAnalysisRepository analysisRepository;
    private final SectorAnalysisRepository sectorAnalysisRepository;
    private final TopicAnalysisRepository topicAnalysisRepository;
    private final CompanyAnalysisClient analysisClient;
    private final ObjectMapper objectMapper;

    @Value("${analysis.target.company:}")
    private String targetCompanyName;

    @Scheduled(fixedRate = 3600000) // Every 1 hour
    public void scheduleCompanyAnalysis() {
        log.info("Starting scheduled analysis for: {}", targetCompanyName);
        if (targetCompanyName == null || targetCompanyName.isBlank()) {
            log.warn("No target company configured (analysis.target.company). Skipping scheduled analysis.");
            return;
        }

        Company target = companyRepository.findAll().stream()
                .filter(c -> targetCompanyName.equalsIgnoreCase(c.getName()))
                .findFirst()
                .orElse(null);

        if (target == null) {
            log.warn("Configured company '{}' not found.", targetCompanyName);
            return;
        }

        analyzeCompanyReviews(target);
    }

    @PostConstruct
    public void runOnceOnStartup() {
        if (targetCompanyName == null || targetCompanyName.isBlank()) {
            log.info("No target company configured for startup run. Skipping.");
            return;
        }
        log.info("Triggering initial scheduled analysis for: {}", targetCompanyName);
        scheduleCompanyAnalysis();
    }

    @Transactional
    public Map<String, Object> analyzeCompanyReviews(Company company) {
        try {
            List<Review> reviews = reviewRepository.findTop100ByCompanyAndStatusOrderByTimestampDesc(
                    company, "processed_for_sentiment"
            );

            if (reviews.isEmpty()) {
                log.info("No reviews to analyze for company: {}", company.getName());
                return Map.of("message", "No reviews to analyze");
            }

            // 🔹 Send data to FastAPI
            Map<String, Object> analysis = analysisClient.analyzeCompanyReviews(company, reviews);
            log.info("📦 Received analysis response for {}: {}", company.getName(), analysis);

            // ✅ Validate structure
            if (analysis == null || !analysis.containsKey("sectors")) {
                log.error("❌ Invalid response structure from FastAPI");
                throw new IllegalArgumentException("Invalid response structure from FastAPI");
            }

            // ✅ Extract overall sentiment
            Double overallSentiment = extractOverallSentiment(analysis);

            // ✅ Extract trend summary and general insights
            String trendSummary = (String) analysis.getOrDefault("trend_summary", "");
            List<String> generalInsights = (List<String>) analysis.getOrDefault("general_insights", new ArrayList<>());

            CompanyAnalysis companyAnalysis = CompanyAnalysis.builder()
                    .company(company)
                    .analyzedAt(LocalDateTime.now())
                    .overallSentiment(overallSentiment)
                    .trendSummary(trendSummary)
                    .analysisJson(objectMapper.writeValueAsString(analysis))
                    .build();

// ✅ Set general insights using the JSON setter
            companyAnalysis.setGeneralInsights(generalInsights);



            // ✅ Process and save sectors
            Object sectorsObj = analysis.get("sectors");
            if (sectorsObj instanceof List<?> sectorsList) {
                for (Object sectorData : sectorsList) {
                    if (sectorData instanceof Map) {
                        Map sectorMap = (Map) sectorData;

                        SectorAnalysis sectorAnalysis = SectorAnalysis.builder()
                                .companyAnalysis(companyAnalysis)
                                .sectorName((String) sectorMap.getOrDefault("sector", "General"))
                                .trend((String) sectorMap.getOrDefault("trend", "Neutral"))
                                .averageSentiment(((Number) sectorMap.getOrDefault("average_sentiment", 0.0)).doubleValue())
                                .build();

                        // ✅ setSuggestions() handles JSON conversion
                        sectorAnalysis.setSuggestions(
                                (List<String>) sectorMap.getOrDefault("suggestions", new ArrayList<>())
                        );

                        companyAnalysis.getSectors().add(sectorAnalysis);

                        log.debug("✅ Added sector: {} with sentiment: {}",
                                sectorAnalysis.getSectorName(), sectorAnalysis.getAverageSentiment());
                    } else {
                        log.error("❌ Invalid sector entry format: {}", sectorData);
                    }
                }
            } else {
                log.error("❌ Unexpected 'sectors' type: {}",
                        sectorsObj != null ? sectorsObj.getClass().getSimpleName() : "null");
            }



            // ✅ Process and save topics
            Object topicsObj = analysis.get("topics");
            if (topicsObj instanceof List<?> topicsList) {
                for (Object topicData : topicsList) {
                    if (topicData instanceof Map) {
                        Map topicMap = (Map) topicData;

                        TopicAnalysis topicAnalysis = TopicAnalysis.builder()
                                .companyAnalysis(companyAnalysis)
                                .topicName((String) topicMap.getOrDefault("topic", "General Topic"))
                                .averageSentiment(((Number) topicMap.getOrDefault("average_sentiment", 0.0)).doubleValue())
                                .countOfPositiveReviews(((Number) topicMap.getOrDefault("count_of_positive_reviews", 0)).intValue())
                                .countOfNegativeReviews(((Number) topicMap.getOrDefault("count_of_negative_reviews", 0)).intValue())
                                .build();

                        // ✅ use new JSON setter methods
                        topicAnalysis.setPositiveReviews(
                                (List<String>) topicMap.getOrDefault("positive_examples", new ArrayList<>())
                        );
                        topicAnalysis.setNegativeReviews(
                                (List<String>) topicMap.getOrDefault("negative_examples", new ArrayList<>())
                        );

                        companyAnalysis.getTopics().add(topicAnalysis);

                        log.debug("✅ Added topic: {} with sentiment: {}",
                                topicAnalysis.getTopicName(), topicAnalysis.getAverageSentiment());
                    } else {
                        log.error("❌ Invalid topic entry format: {}", topicData);
                    }
                }
            } else {
                log.warn("⚠️ No topics found in analysis response");
            }


            // ✅ Save everything (cascade will save related entities)
            CompanyAnalysis savedAnalysis = analysisRepository.save(companyAnalysis);

            log.info("✅ Saved analysis with {} sectors and {} topics",
                    companyAnalysis.getSectors().size(),
                    companyAnalysis.getTopics().size());

            // ✅ Update review statuses
            for (Review review : reviews) {
                review.setStatus("PROCESSED");
            }
            reviewRepository.saveAll(reviews);

            log.info("✅ Successfully analyzed {} reviews for company: {}", reviews.size(), company.getName());
            return analysis;

        } catch (Exception e) {
            log.error("❌ Error analyzing reviews for company {}: {}",
                    company.getName(), e.getMessage(), e);
            return Map.of("error", e.getMessage());
        }
    }

    private Double extractOverallSentiment(Map<String, Object> analysis) {
        try {
            if (analysis == null || !analysis.containsKey("overall_sentiment")) {
                log.warn("⚠️ No 'overall_sentiment' key found in analysis");
                return 0.0;
            }

            Object sentimentValue = analysis.get("overall_sentiment");
            if (sentimentValue instanceof Number num) {
                return num.doubleValue();
            } else if (sentimentValue instanceof String str) {
                return Double.parseDouble(str);
            }

            log.warn("⚠️ Unexpected type for overall_sentiment: {}",
                    sentimentValue.getClass().getSimpleName());
            return 0.0;

        } catch (Exception e) {
            log.error("Error extracting overall sentiment: {}", e.getMessage());
            return 0.0;
        }
    }

    public CompanyAnalysis getLatestAnalysis(Company company) {
        return analysisRepository.findTopByCompanyOrderByAnalyzedAtDesc(company)
                .orElseThrow(() -> new RuntimeException("No analysis found for company: " + company.getName()));
    }

    public List<CompanyAnalysis> getAllAnalysesForCompany(Company company) {
        return analysisRepository.findByCompanyOrderByAnalyzedAtDesc(company);
    }

    public List<SectorAnalysis> getSectorsForAnalysis(Long analysisId) {
        return sectorAnalysisRepository.findByCompanyAnalysisIdOrderByAverageSentimentDesc(analysisId);
    }

    public List<TopicAnalysis> getTopicsForAnalysis(Long analysisId) {
        return topicAnalysisRepository.findByCompanyAnalysisIdOrderByAverageSentimentDesc(analysisId);
    }

    public List<SectorAnalysis> getWorstPerformingSectors(Long analysisId, int limit) {
        return sectorAnalysisRepository.findByCompanyAnalysisIdOrderByAverageSentimentDesc(analysisId)
                .stream()
                .sorted(Comparator.comparing(SectorAnalysis::getAverageSentiment))
                .limit(limit)
                .toList();
    }

    public List<TopicAnalysis> getBestPerformingTopics(Long analysisId, int limit) {
        return topicAnalysisRepository.findByCompanyAnalysisIdOrderByAverageSentimentDesc(analysisId)
                .stream()
                .limit(limit)
                .toList();
    }
}