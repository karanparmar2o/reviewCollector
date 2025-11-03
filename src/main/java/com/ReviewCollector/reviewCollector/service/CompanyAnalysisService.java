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
        // Reuse scheduled logic to keep behavior consistent
        scheduleCompanyAnalysis();
    }

    @Transactional
    public void analyzeCompanyReviews(Company company) {
        try {
            // Find up to 100 unprocessed reviews for this company
            // Use the derived query method (fixed JPQL->derived query change)
            List<Review> reviews = reviewRepository.findTop100ByCompanyAndStatusOrderByTimestampDesc(company, "processed_for_sentiment");
            if (reviews.isEmpty()) {
                log.info("No reviews to analyze for company: {}", company.getName());
                return;
            }

            // Send to FastAPI for analysis
           // Map<String, Object> analysis = analysisClient.analyzeCompanyReviews(company, reviews);
Map<String, Object> analysis = analysisClient.analyzeCompanyReviews(company, reviews);
log.info("📦 Received analysis response: {}", analysis);
            // Extract overall sentiment from response
            // Support multiple possible keys returned by the FastAPI/Gemini response
            Double overallSentiment = 0.0;
            if (analysis.containsKey("overall_sentiment")) {
                overallSentiment = Double.valueOf(analysis.get("overall_sentiment").toString());
            } else if (analysis.containsKey("overall_sentiment_score")) {
                overallSentiment = Double.valueOf(analysis.get("overall_sentiment_score").toString());
            } else if (analysis.containsKey("overallSentiment")) {
                overallSentiment = Double.valueOf(analysis.get("overallSentiment").toString());
            }

            // Save the analysis result
            CompanyAnalysis result = CompanyAnalysis.builder()
                .company(company)
                .analyzedAt(LocalDateTime.now())
                .overallSentiment(overallSentiment)
                .analysisJson(objectMapper.writeValueAsString(analysis))
                .build();
            analysisRepository.save(result);

            // Mark reviews as processed (use a consistent status value)
            reviews.forEach(review -> {
                review.setStatus("processed");
                reviewRepository.save(review);
            });

            log.info("Successfully analyzed {} reviews for company: {}", reviews.size(), company.getName());
            
        } catch (Exception e) {
            log.error("Error analyzing reviews for company {}: {}", company.getName(), e.getMessage(), e);
        }
    }

    public CompanyAnalysis getLatestAnalysis(Company company) {
        return analysisRepository.findTopByCompanyOrderByAnalyzedAtDesc(company)
            .orElseThrow(() -> new RuntimeException("No analysis found for company: " + company.getName()));
    }
}