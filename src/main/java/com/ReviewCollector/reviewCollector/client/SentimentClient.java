package com.ReviewCollector.reviewCollector.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class SentimentClient {
    private static final Logger logger = LoggerFactory.getLogger(SentimentClient.class);

    private final String sentimentApiUrl;
    private final RestTemplate restTemplate = new RestTemplate();

    public SentimentClient(@Value("${sentiment.api.url}") String sentimentApiUrl) {
        this.sentimentApiUrl = sentimentApiUrl;
    }

    public SentimentResult analyze(String text) {
        if (sentimentApiUrl == null || sentimentApiUrl.trim().isEmpty()) {
            throw new IllegalStateException("❌ Sentiment API URL is not configured in application.properties");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = new HashMap<>();
            body.put("text", text);

            HttpEntity<Map<String, String>> req = new HttpEntity<>(body, headers);

            logger.info("📡 Calling Sentiment API: {} with text: {}", sentimentApiUrl, text);

            @SuppressWarnings("unchecked")
            Map<String, Object> resp = restTemplate.postForObject(sentimentApiUrl, req, Map.class);

            if (resp == null) {
                throw new IllegalStateException("❌ Sentiment API returned null response");
            }

            String sentiment = resp.get("sentiment") != null ? resp.get("sentiment").toString() : null;
            Double score = resp.get("score") instanceof Number ? ((Number) resp.get("score")).doubleValue() : null;
            String alert = resp.get("alert") != null ? resp.get("alert").toString() : null;

            logger.info("✅ Model Response: sentiment={}, score={}, alert={}", sentiment, score, alert);
            return new SentimentResult(sentiment, score, alert);

        } catch (RestClientException ex) {
            logger.error("🚨 Failed to reach Sentiment API: {}", ex.getMessage());
            throw new RuntimeException("Failed to connect to Sentiment API at " + sentimentApiUrl, ex);
        }
    }

    public static class SentimentResult {
        private final String sentiment;
        private final Double score;
        private final String alert;

        public SentimentResult(String sentiment, Double score, String alert) {
            this.sentiment = sentiment;
            this.score = score;
            this.alert = alert;
        }

        public String getSentiment() {
            return sentiment;
        }

        public Double getScore() {
            return score;
        }

        public String getAlert() {
            return alert;
        }
    }
}
