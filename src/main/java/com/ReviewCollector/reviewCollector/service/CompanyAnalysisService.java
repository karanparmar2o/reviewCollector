package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.client.CompanyAnalysisClient;
import com.ReviewCollector.reviewCollector.model.*;
import com.ReviewCollector.reviewCollector.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Scheduled(fixedRate = 3600000) // 1 hour in milliseconds
    public void scheduleCompanyAnalysis() {
        log.info("Starting scheduled company analysis...");
        List<Company> companies = companyRepository.findAll();
        companies.forEach(this::analyzeCompanyReviews);
    }

    @Transactional
    public void analyzeCompanyReviews(Company company) {
        try {
            // Find up to 100 unprocessed reviews for this company
            List<Review> reviews = reviewRepository.findByCompanyAndStatus(company, "processed_for_sentiment");
            if (reviews.isEmpty()) {
                log.info("No reviews to analyze for company: {}", company.getName());
                return;
            }

            // Send to FastAPI for analysis
            Map<String, Object> analysis = analysisClient.analyzeCompanyReviews(company, reviews);

            // Extract overall sentiment from response
            Double overallSentiment = analysis.containsKey("overall_sentiment") 
                ? Double.valueOf(analysis.get("overall_sentiment").toString()) 
                : 0.0;

            // Save the analysis result
            CompanyAnalysis result = CompanyAnalysis.builder()
                .company(company)
                .analyzedAt(LocalDateTime.now())
                .overallSentiment(overallSentiment)
                .analysisJson(objectMapper.writeValueAsString(analysis))
                .build();
            analysisRepository.save(result);

            // Mark reviews as processed
            reviews.forEach(review -> {
                review.setStatus("PROCESSED");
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