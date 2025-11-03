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
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyAnalysisService {
    private final CompanyRepository companyRepository;
    private final ReviewRepository reviewRepository;
    private final CompanyAnalysisRepository analysisRepository;
    private final CompanyAnalysisClient analysisClient;
    private final ObjectMapper objectMapper;
    
    @Value("${analysis.target.company:}")
    private String targetCompanyName;

    @Scheduled(fixedRate = 3600000) // 1 hour in milliseconds
    public void scheduleCompanyAnalysis() {
        log.info("Starting scheduled analysis for one company: {}", targetCompanyName);
        if (targetCompanyName == null || targetCompanyName.isBlank()) {
            log.warn("No target company configured (analysis.target.company). Skipping scheduled analysis.");
            return;
        }

        List<Company> companies = companyRepository.findAll();
        Company target = companies.stream()
            .filter(c -> targetCompanyName.equalsIgnoreCase(c.getName()))
            .findFirst()
            .orElse(null);

        if (target == null) {
            log.warn("Configured target company '{}' not found. Skipping analysis.", targetCompanyName);
            return;
        }

        analyzeCompanyReviews(target);
    }

    @PostConstruct
    public void runOnceOnStartup() {
        if (targetCompanyName == null || targetCompanyName.isBlank()) {
            log.info("No target company configured for startup run (analysis.target.company). Skipping initial analysis.");
            return;
        }
        log.info("Triggering initial scheduled analysis for one company: {}", targetCompanyName);
        scheduleCompanyAnalysis();
    }

    @Transactional
    public void analyzeCompanyReviews(Company company) {
        try {
            log.info("🔍 Starting analysis for company: {}", company.getName());
            
            // Find up to 100 unprocessed reviews for this company
            List<Review> reviews = reviewRepository.findTop100ByCompanyAndStatusOrderByTimestampDesc(
                company, "processed_for_sentiment");
                
            if (reviews.isEmpty()) {
                log.info("No reviews to analyze for company: {}", company.getName());
                return;
            }

            log.info("📊 Found {} reviews to analyze for company: {}", reviews.size(), company.getName());

            // Send to FastAPI for analysis
            Map<String, Object> analysis = analysisClient.analyzeCompanyReviews(company, reviews);
            
            log.info("📦 Received analysis response with {} keys: {}", 
                analysis.size(), analysis.keySet());
            log.debug("📦 Full analysis response: {}", analysis);

            // ✅ Extract overall sentiment with proper error handling
            Double overallSentiment = extractOverallSentiment(analysis);
            
            if (overallSentiment == null) {
                log.error("❌ Could not extract overall sentiment from analysis response");
                log.error("Response keys: {}", analysis.keySet());
                log.error("Full response: {}", analysis);
                throw new RuntimeException("Invalid analysis response: missing sentiment score");
            }
            
            log.info("✅ Extracted overall sentiment: {}", overallSentiment);

            // ✅ Save the analysis result
            CompanyAnalysis result = CompanyAnalysis.builder()
                .company(company)
                .analyzedAt(LocalDateTime.now())
                .overallSentiment(overallSentiment)
                .analysisJson(objectMapper.writeValueAsString(analysis))
                .build();
                
            CompanyAnalysis saved = analysisRepository.save(result);
            log.info("💾 Saved analysis with ID: {}", saved.getId());

            // ✅ Mark reviews as processed
            reviews.forEach(review -> {
                review.setStatus("processed");
                reviewRepository.save(review);
            });

            log.info("✅ Successfully analyzed {} reviews for company: {}", 
                reviews.size(), company.getName());
            
        } catch (Exception e) {
            log.error("❌ Error analyzing reviews for company {}: {}", 
                company.getName(), e.getMessage());
            log.error("Stack trace: ", e);
            throw new RuntimeException("Analysis failed for company: " + company.getName(), e);
        }
    }

    /**
     * Extract overall sentiment from FastAPI response
     * Handles multiple possible response formats
     */
    private Double extractOverallSentiment(Map<String, Object> analysis) {
        try {
            // Try multiple possible keys in order of preference
            String[] possibleKeys = {
                "overall_sentiment_score",  // FastAPI snake_case
                "overallSentimentScore",    // camelCase
                "overall_sentiment",        // alternative
                "overallSentiment",         // alternative
                "sentiment_score",          // alternative
                "sentimentScore"            // alternative
            };

            for (String key : possibleKeys) {
                if (analysis.containsKey(key) && analysis.get(key) != null) {
                    Object value = analysis.get(key);
                    log.debug("🔑 Found sentiment with key '{}': {}", key, value);
                    
                    if (value instanceof Number) {
                        return ((Number) value).doubleValue();
                    } else if (value instanceof String) {
                        try {
                            return Double.parseDouble((String) value);
                        } catch (NumberFormatException e) {
                            log.warn("Could not parse sentiment value '{}' as double", value);
                        }
                    }
                }
            }

            // If no direct key found, try nested "sectors.average_sentiment"
            if (analysis.containsKey("sectors") && analysis.get("sectors") instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> sectors = (Map<String, Object>) analysis.get("sectors");
                
                if (sectors.containsKey("average_sentiment")) {
                    Object value = sectors.get("average_sentiment");
                    log.debug("🔑 Found sentiment in sectors.average_sentiment: {}", value);
                    
                    if (value instanceof Number) {
                        return ((Number) value).doubleValue();
                    }
                }
            }

            log.warn("⚠️ Could not find sentiment score in response. Available keys: {}", 
                analysis.keySet());
            return null;
            
        } catch (Exception e) {
            log.error("Error extracting sentiment: {}", e.getMessage());
            return null;
        }
    }

    public CompanyAnalysis getLatestAnalysis(Company company) {
        return analysisRepository.findTopByCompanyOrderByAnalyzedAtDesc(company)
            .orElseThrow(() -> new RuntimeException("No analysis found for company: " + company.getName()));
    }
}