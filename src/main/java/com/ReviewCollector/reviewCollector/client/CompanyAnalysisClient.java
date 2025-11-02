package com.ReviewCollector.reviewCollector.client;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CompanyAnalysisClient {
    private final RestTemplate restTemplate;

    @Value("${fastapi.base.url:http://localhost:8000}")
    private String fastApiBaseUrl;

    public Map<String, Object> analyzeCompanyReviews(Company company, List<Review> reviews) {
        String url = fastApiBaseUrl + "/analyze/company";

        var request = new CompanyAnalysisRequest(
            company.getName(),
            reviews.stream()
                .map(r -> new ReviewData(r.getReviewId(), r.getFeedback(), r.getScore()))
                .collect(Collectors.toList())
        );

        return restTemplate.postForObject(url, request, Map.class);
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    private static class CompanyAnalysisRequest {
        private String company_name;
        private List<ReviewData> reviews;
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    private static class ReviewData {
        private Long id;
        private String text;
        private Double sentiment_score;
    }
}