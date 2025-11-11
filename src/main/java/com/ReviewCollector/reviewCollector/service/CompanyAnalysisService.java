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
    private final SuggestionService suggestionService; // ✅ Added this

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
            List<Review> reviews = reviewRepository.findTop100ByCompanyAndStatusOrderByTimestampDesc(
                    company, "processed_for_sentiment"
            );

            if (reviews.isEmpty()) {
                log.info("⚠️ No reviews to analyze for company: {}", company.getName());
                return Map.of("message", "No reviews to analyze for " + company.getName());
            }

            Map<String, Object> analysis = analysisClient.analyzeCompanyReviews(company, reviews);
            if (analysis == null) {
                return Map.of("error", "No response from FastAPI");
            }

            if (analysis.containsKey("error") || analysis.containsKey("errors")) {
                return analysis;
            }

            if (!analysis.containsKey("sectors")) {
                return Map.of("error", "Invalid response structure from FastAPI", "availableKeys", analysis.keySet());
            }

            Double overallSentiment = extractOverallSentiment(analysis);
            String trendSummary = (String) analysis.getOrDefault("trend_summary", "");
            List<String> generalInsights = (List<String>) analysis.getOrDefault("general_insights", new ArrayList<>());

            CompanyAnalysis companyAnalysis = CompanyAnalysis.builder()
                    .company(company)
                    .analyzedAt(LocalDateTime.now())
                    .overallSentiment(overallSentiment)
                    .trendSummary(trendSummary)
                    .analysisJson(objectMapper.writeValueAsString(analysis))
                    .build();

            companyAnalysis.setGeneralInsights(generalInsights);

            // ✅ Process sectors - just add to collection, don't save yet
            Object sectorsObj = analysis.get("sectors");
            if (sectorsObj instanceof List<?> sectorsList) {
                for (Object sectorData : sectorsList) {
                    if (sectorData instanceof Map) {
                        Map sectorMap = (Map) sectorData;

                        String sectorName = (String) sectorMap.getOrDefault("sector", "General");
                        String trend = (String) sectorMap.getOrDefault("trend", "Neutral");
                        Double avgSentiment = ((Number) sectorMap.getOrDefault("average_sentiment", 0.0)).doubleValue();
                        List<String> suggestions = (List<String>) sectorMap.getOrDefault("suggestions", new ArrayList<>());

                        // ✅ Find or create sector
                        Sector sector = sectorRepository.findByCompanyAndName(company, sectorName)
                                .orElseGet(() -> {
                                    Sector newSector = new Sector();
                                    newSector.setCompany(company);
                                    newSector.setName(sectorName);
                                    return sectorRepository.save(newSector);
                                });

                        // ✅ Create SectorAnalysis
                        SectorAnalysis sectorAnalysis = SectorAnalysis.builder()
                                .companyAnalysis(companyAnalysis)
                                .sectorName(sectorName)
                                .trend(trend)
                                .averageSentiment(avgSentiment)
                                .build();

                        sectorAnalysis.setSuggestions(suggestions);

                        // ✅ ONLY add to parent collection - don't save yet
                        companyAnalysis.getSectors().add(sectorAnalysis);

                        // ❌ REMOVE THIS LINE:
                        // sectorAnalysisRepository.save(sectorAnalysis);
                    }
                }
            }

            // ✅ Process topics - just add to collection, don't save yet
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

                        topicAnalysis.setPositiveReviews(
                                (List<String>) topicMap.getOrDefault("positive_examples", new ArrayList<>())
                        );
                        topicAnalysis.setNegativeReviews(
                                (List<String>) topicMap.getOrDefault("negative_examples", new ArrayList<>())
                        );

                        // ✅ ONLY add to parent collection - don't save yet
                        companyAnalysis.getTopics().add(topicAnalysis);

                        // ❌ REMOVE THIS LINE:
                        // topicAnalysisRepository.save(topicAnalysis);
                    }
                }
            }

            // ✅ Save parent - this cascades to all children
            log.info("💾 Saving CompanyAnalysis with {} sectors and {} topics",
                    companyAnalysis.getSectors().size(),
                    companyAnalysis.getTopics().size());

            CompanyAnalysis savedAnalysis = analysisRepository.save(companyAnalysis);

            log.info("✅ CompanyAnalysis saved with ID: {}", savedAnalysis.getId());

            // ✅ NOW create suggestions after everything is saved
            for (SectorAnalysis sectorAnalysis : savedAnalysis.getSectors()) {
                List<String> suggestionTexts = sectorAnalysis.getSuggestions();

                if (suggestionTexts != null && !suggestionTexts.isEmpty()) {
                    for (String suggestionText : suggestionTexts) {
                        try {
                            suggestionService.createSuggestion(
                                    suggestionText,
                                    sectorAnalysis.getSectorName(),
                                    "MEDIUM",
                                    company,
                                    sectorAnalysis
                            );
                            log.info("💡 Suggestion added for sector '{}'", sectorAnalysis.getSectorName());
                        } catch (Exception e) {
                            log.error("⚠️ Failed to save suggestion: {}", e.getMessage());
                            // Don't fail the whole transaction for suggestion errors
                        }
                    }
                }
            }

            // ✅ Update review statuses
            for (Review review : reviews) {
                review.setStatus("PROCESSED");
            }
            reviewRepository.saveAll(reviews);

            log.info("🎯 Successfully analyzed company '{}' with {} reviews", company.getName(), reviews.size());
            return analysis;

        } catch (Exception e) {
            log.error("❌ Error analyzing company '{}': {}", company.getName(), e.getMessage(), e);
            return Map.of("error", e.getMessage(), "company", company.getName());
        }
    }
    private Double extractOverallSentiment(Map<String, Object> analysis) {
        try {
            if (analysis == null || !analysis.containsKey("overall_sentiment")) return 0.0;
            Object value = analysis.get("overall_sentiment");
            if (value instanceof Number num) return num.doubleValue();
            if (value instanceof String str) return Double.parseDouble(str);
        } catch (Exception e) {
            log.error("Error extracting sentiment: {}", e.getMessage());
        }
        return 0.0;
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
