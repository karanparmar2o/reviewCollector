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
    private final SectorRepository sectorRepository;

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
        log.info("🔍 Starting analysis for company: {} (ID: {})", company.getName(), company.getCompanyId());

        try {
            log.info("📊 Fetching reviews for company: {}", company.getName());
            List<Review> reviews = reviewRepository.findTop100ByCompanyAndStatusOrderByTimestampDesc(
                    company, "processed_for_sentiment"
            );
            log.info("✅ Found {} reviews with status 'processed_for_sentiment'", reviews.size());

            if (reviews.isEmpty()) {
                log.info("⚠️ No reviews to analyze for company: {}", company.getName());
                return Map.of("message", "No reviews to analyze for " + company.getName());
            }

            log.info("🚀 Calling FastAPI for analysis...");
            Map<String, Object> analysis = analysisClient.analyzeCompanyReviews(company, reviews);
            log.info("✅ Received response from FastAPI");

            if (analysis == null) {
                log.error("❌ Analysis response is null");
                return Map.of("error", "No response from FastAPI");
            }

            if (analysis.containsKey("error") || analysis.containsKey("errors")) {
                log.warn("⚠️ FastAPI reported an error: {}", analysis);
                return analysis;
            }

            if (!analysis.containsKey("sectors")) {
                log.error("❌ Invalid response structure from FastAPI: missing 'sectors' key");
                return Map.of("error", "Invalid response structure from FastAPI", "availableKeys", analysis.keySet());
            }

            log.info("✅ Extracting overall sentiment...");
            Double overallSentiment = extractOverallSentiment(analysis);
            log.info("📈 Overall sentiment: {}", overallSentiment);

            log.info("📝 Extracting trend summary and insights...");
            String trendSummary = (String) analysis.getOrDefault("trend_summary", "");
            List<String> generalInsights = (List<String>) analysis.getOrDefault("general_insights", new ArrayList<>());

            log.info("💾 Creating CompanyAnalysis entity...");
            CompanyAnalysis companyAnalysis = CompanyAnalysis.builder()
                    .company(company)
                    .analyzedAt(LocalDateTime.now())
                    .overallSentiment(overallSentiment)
                    .trendSummary(trendSummary)
                    .analysisJson(objectMapper.writeValueAsString(analysis))
                    .build();

            companyAnalysis.setGeneralInsights(generalInsights);
            log.info("✅ CompanyAnalysis entity created");

            log.info("🔄 Processing sectors...");
            Object sectorsObj = analysis.get("sectors");
            if (sectorsObj instanceof List<?> sectorsList) {
                log.info("📊 Found {} sectors to process", sectorsList.size());

                for (int i = 0; i < sectorsList.size(); i++) {
                    Object sectorData = sectorsList.get(i);
                    log.info("🔍 Processing sector {}/{}", i + 1, sectorsList.size());

                    if (sectorData instanceof Map) {
                        Map sectorMap = (Map) sectorData;
                        String sectorName = (String) sectorMap.getOrDefault("sector", "General");
                        log.info("   Sector name: {}", sectorName);

                        String trend = (String) sectorMap.getOrDefault("trend", "Neutral");
                        Double avgSentiment = ((Number) sectorMap.getOrDefault("average_sentiment", 0.0)).doubleValue();
                        List<String> suggestions = (List<String>) sectorMap.getOrDefault("suggestions", new ArrayList<>());

                        log.info("🔍 Looking up or creating sector: {}", sectorName);
                        Sector sector = sectorRepository.findByCompanyAndName(company, sectorName)
                                .orElseGet(() -> {
                                    log.info("   Creating new sector: {}", sectorName);
                                    Sector newSector = new Sector();
                                    newSector.setCompany(company);
                                    newSector.setName(sectorName);
                                    return sectorRepository.save(newSector);
                                });
                        log.info("✅ Sector entity ready: {}", sector.getName());

                        log.info("📝 Creating SectorAnalysis...");
                        SectorAnalysis sectorAnalysis = SectorAnalysis.builder()
                                .companyAnalysis(companyAnalysis)
                                .sectorName(sector.getName())
                                .trend(trend)
                                .averageSentiment(avgSentiment)
                                .build();

                        sectorAnalysis.setSuggestions(suggestions);
                        companyAnalysis.getSectors().add(sectorAnalysis);
                        log.info("✅ Sector analysis added");
                    }
                }
            }

            log.info("🔄 Processing topics...");
            Object topicsObj = analysis.get("topics");
            if (topicsObj instanceof List<?> topicsList) {
                log.info("📊 Found {} topics to process", topicsList.size());

                for (int i = 0; i < topicsList.size(); i++) {
                    Object topicData = topicsList.get(i);
                    log.info("🔍 Processing topic {}/{}", i + 1, topicsList.size());

                    if (topicData instanceof Map) {
                        Map topicMap = (Map) topicData;
                        String topicName = (String) topicMap.getOrDefault("topic", "General Topic");
                        log.info("   Topic name: {}", topicName);

                        TopicAnalysis topicAnalysis = TopicAnalysis.builder()
                                .companyAnalysis(companyAnalysis)
                                .topicName(topicName)
                                .averageSentiment(((Number) topicMap.getOrDefault("average_sentiment", 0.0)).doubleValue())
                                .countOfPositiveReviews(((Number) topicMap.getOrDefault("count_of_positive_reviews", 0)).intValue())
                                .countOfNegativeReviews(((Number) topicMap.getOrDefault("count_of_negative_reviews", 0)).intValue())
                                .build();

                        topicAnalysis.setPositiveReviews(
                                (List<String>) topicMap.getOrDefault("positive_examples", new ArrayList<>())
                        );
                        topicAnalysis.setNegativeReviews(
                                (List<String>) topicMap.getOrDefault("negative_examples", new ArrayList<>())
                        );

                        companyAnalysis.getTopics().add(topicAnalysis);
                        log.info("✅ Topic analysis added");
                    }
                }
            }

            log.info("💾 Saving CompanyAnalysis to database...");
            CompanyAnalysis savedAnalysis = analysisRepository.save(companyAnalysis);
            log.info("✅ Saved analysis with ID: {}", savedAnalysis.getId());

            log.info("🔄 Updating review statuses...");
            for (Review review : reviews) {
                review.setStatus("PROCESSED");
            }
            reviewRepository.saveAll(reviews);
            log.info("✅ Updated {} review statuses", reviews.size());

            log.info("🎉 Successfully analyzed {} reviews for company: {}", reviews.size(), company.getName());
            return analysis;

        } catch (Exception e) {
            log.error("❌ ERROR at some point in analysis for company {}", company.getName());
            log.error("❌ Exception type: {}", e.getClass().getName());
            log.error("❌ Exception message: {}", e.getMessage());
            log.error("❌ Stack trace:", e);
            return Map.of("error", e.getMessage(), "company", company.getName());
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
