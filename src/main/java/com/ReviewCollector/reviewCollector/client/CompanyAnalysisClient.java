package com.ReviewCollector.reviewCollector.client;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.Review;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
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
    private final ObjectMapper objectMapper;

    public CompanyAnalysisClient() {
        objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT); // ✅ Pretty print JSON
    }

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

            log.debug("📤 Request Payload:\n{}", objectMapper.writeValueAsString(payload));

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

            // ✅ Check for response status
            if (!response.getStatusCode().is2xxSuccessful()) {
                int statusCode = response.getStatusCode().value();
                String errorBody = response.getBody();
                log.error("❌ FastAPI returned non-2xx status: {} - Body: {}", statusCode, errorBody);
                throw new RuntimeException("FastAPI error: " + statusCode + " - " + errorBody);
            }

            String body = response.getBody();
            if (body == null || body.trim().isEmpty()) {
                log.error("❌ FastAPI returned empty body");
                throw new RuntimeException("Empty response from FastAPI");
            }

            // ✅ Parse and log response
            JsonNode jsonNode = objectMapper.readTree(body);
            String prettyJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonNode);

            log.info("\n🧠 FastAPI Response for Company '{}':\n{}", company.getName(), prettyJson);

            // ✅ Check if message like Gemini ("✅ Analysis triggered for company") exists
            if (jsonNode.has("detail")) {
                log.info("✅ {}", jsonNode.get("detail").asText());
            } else if (body.contains("✅ Analysis triggered")) {
                log.info("{}", body.trim());
            }

            // ✅ Convert to Map and return
            @SuppressWarnings("unchecked")
            Map<String, Object> parsedResponse = objectMapper.convertValue(jsonNode, Map.class);

            log.info("✅ Successfully parsed response with {} keys", parsedResponse.size());
            log.debug("📊 Parsed Keys: {}", parsedResponse.keySet());

            // Normalize/unwrap common wrapper keys that may contain the real analysis
            if (parsedResponse.containsKey("sectors")) {
                return parsedResponse;
            }

            String[] wrappers = new String[]{"data", "result", "analysis", "payload"};
            for (String w : wrappers) {
                Object inner = parsedResponse.get(w);
                if (inner instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> innerMap = (Map<String, Object>) inner;
                    if (innerMap.containsKey("sectors")) {
                        log.info("🔧 Unwrapped FastAPI response from '{}' wrapper", w);
                        return innerMap;
                    }
                }
            }

            // If response contains an explicit error field, propagate it
            if (parsedResponse.containsKey("error") || parsedResponse.containsKey("errors")) {
                log.warn("⚠️ FastAPI returned error payload: {}", parsedResponse);
                return parsedResponse;
            }

            // Unknown structure: return an informative error map (service will log and return this to caller)
            log.error("❌ Unexpected FastAPI response structure: keys={}", parsedResponse.keySet());
            return Map.of("error", "Unexpected FastAPI response structure", "keys", parsedResponse.keySet(), "raw", prettyJson);

        } catch (RestClientException e) {
            log.error("❌ RestClient error calling FastAPI for company {}: {}", company.getName(), e.getMessage());
            log.debug("Stack trace: ", e);
            throw new RuntimeException("Failed to connect to FastAPI: " + e.getMessage(), e);

        } catch (Exception e) {
            log.error("❌ Unexpected error calling FastAPI for company {}: {}", company.getName(), e.getMessage());
            log.debug("Stack trace: ", e);
            throw new RuntimeException("Error analyzing company: " + e.getMessage(), e);
        }
    }
}
