package com.ReviewCollector.reviewCollector.client;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.Review;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

@Slf4j
@Component
public class CompanyAnalysisClient {

    @Value("${fastapi.base.url}")
    private String fastApiBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> analyzeCompanyReviews(Company company, List<Review> reviews) {
        try {
            String url = fastApiBaseUrl + "/analyze/company";

            // ✅ Prepare payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("company_name", company.getName());

            List<Map<String, Object>> reviewList = new ArrayList<>();
            for (Review r : reviews) {
                Map<String, Object> reviewMap = new HashMap<>();
                reviewMap.put("id", r.getReviewId());          // ✅ matches your entity
                reviewMap.put("text", r.getFeedback());        // ✅ send feedback as text
                reviewMap.put("sentiment_score", r.getScore()); // ✅ send numeric score
                reviewList.add(reviewMap);
            }
            payload.put("reviews", reviewList);

            // ✅ Prepare headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);
        ResponseEntity<String> response = restTemplate.exchange(
            url,
            HttpMethod.POST,
            requestEntity,
            String.class
        );

        log.info("✅ Analysis triggered for company: {}", company.getName());

            if (!response.getStatusCode().is2xxSuccessful()) {
                int statusCode = response.getStatusCode().value();
                log.error("Non-success response from FastAPI: {} {}", statusCode, response.getBody());
                return Map.of("error", "FastAPI returned non-2xx status", "status", statusCode);
            }

        // ✅ Log and parse JSON response
        String body = response.getBody();
        log.info("📊 Raw Response from FastAPI: {}", body);

            @SuppressWarnings("unchecked")
            Map<String, Object> parsedResponse = objectMapper.readValue(body, Map.class);
        return parsedResponse;

        } catch (Exception e) {
            log.error("❌ Error calling FastAPI for company {}: {}", company.getName(), e.getMessage(), e);
            return Map.of("error", "FastAPI call failed", "details", e.getMessage());
        }
    }
}
