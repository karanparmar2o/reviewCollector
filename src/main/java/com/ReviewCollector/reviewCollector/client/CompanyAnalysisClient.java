package com.ReviewCollector.reviewCollector.client;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.Review;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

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
            
            log.info("🚀 Calling FastAPI at: {}", url);

            // ✅ Prepare payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("company_name", company.getName());

            List<Map<String, Object>> reviewList = new ArrayList<>();
            for (Review r : reviews) {
                Map<String, Object> reviewMap = new HashMap<>();
                reviewMap.put("id", r.getReviewId());
                reviewMap.put("text", r.getFeedback());
                reviewMap.put("sentiment_score", r.getScore());
                reviewList.add(reviewMap);
            }
            payload.put("reviews", reviewList);

            log.debug("📤 Request payload: {}", objectMapper.writeValueAsString(payload));

            // ✅ Prepare headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);
            
            // ✅ Make the request
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                String.class
            );

            // ✅ Check status code
            if (!response.getStatusCode().is2xxSuccessful()) {
                int statusCode = response.getStatusCode().value();
                String errorBody = response.getBody();
                log.error("❌ FastAPI returned non-2xx status: {} - Body: {}", statusCode, errorBody);
                throw new RuntimeException("FastAPI error: " + statusCode + " - " + errorBody);
            }

            // ✅ Parse response
            String body = response.getBody();
            
            if (body == null || body.trim().isEmpty()) {
                log.error("❌ FastAPI returned empty body");
                throw new RuntimeException("Empty response from FastAPI");
            }
            
            log.info("📥 Raw Response from FastAPI: {}", body);

            // ✅ Parse to JsonNode first to handle nested structures better
            JsonNode jsonNode = objectMapper.readTree(body);
            
            // ✅ Convert to Map preserving structure
            @SuppressWarnings("unchecked")
            Map<String, Object> parsedResponse = objectMapper.convertValue(jsonNode, Map.class);
            
            log.info("✅ Successfully parsed response with {} keys", parsedResponse.size());
            log.debug("📊 Parsed keys: {}", parsedResponse.keySet());
            
            return parsedResponse;

        } catch (RestClientException e) {
            log.error("❌ RestClient error calling FastAPI for company {}: {}", 
                company.getName(), e.getMessage());
            log.error("Stack trace: ", e);
            throw new RuntimeException("Failed to connect to FastAPI: " + e.getMessage(), e);
            
        } catch (Exception e) {
            log.error("❌ Unexpected error calling FastAPI for company {}: {}", 
                company.getName(), e.getMessage());
            log.error("Stack trace: ", e);
            throw new RuntimeException("Error analyzing company: " + e.getMessage(), e);
        }
    }
}