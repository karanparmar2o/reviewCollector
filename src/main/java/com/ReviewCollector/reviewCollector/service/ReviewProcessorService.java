package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.client.SentimentClient;
import com.ReviewCollector.reviewCollector.model.Review;
import com.ReviewCollector.reviewCollector.service.SuggestionService;
import com.ReviewCollector.reviewCollector.repository.ReviewRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class ReviewProcessorService {

    private final ReviewRepository repository;
    private final SentimentClient sentimentClient;
    private final AlertService alertService;
    private final SuggestionService suggestionService;

    public void processAllPending() {
        List<Review> pending = repository.findByStatus("pending_analysis");

        if (pending.isEmpty()) {
            log.info("No pending reviews to process");
            return;
        }

        log.info("Processing {} pending reviews", pending.size());

        for (Review review : pending) {
            process(review);
        }
    }

    public boolean processById(Long id) {
        return repository.findById(id)
                .map(review -> {
                    process(review);
                    return true;
                })
                .orElse(false);
    }

    private void process(Review review) {
        try {
            SentimentClient.SentimentResult result = sentimentClient.analyze(review.getFeedback());

            review.setSentiment(result.getSentiment());
            review.setScore(result.getScore());
            review.setStatus("processed_for_sentiment");
            review.setTimestamp(LocalDateTime.now());

            repository.save(review);

            if (shouldTriggerAlert(review)) {
                alertService.triggerAlert(review);
                
                // Create a high-priority suggestion for negative reviews
                suggestionService.createSuggestion(
                    review,
                    String.format("Urgent attention needed for negative review from %s. Score: %s", 
                                review.getUsername(), review.getScore()),
                    "HIGH"
                );
            }
            // Create normal suggestion for neutral/positive reviews that mention specific issues
            else if (review.getFeedback().toLowerCase().matches(".*(improve|could be better|suggestion).*")) {
                suggestionService.createSuggestion(
                    review,
                    String.format("Customer feedback for improvement from %s: %s", 
                                review.getUsername(), review.getFeedback()),
                    "MEDIUM"
                );
            }

            log.info("✅ Processed review ID: {} | Sentiment: {} | Score: {}", 
                     review.getReviewId(), review.getSentiment(), review.getScore());

        } catch (Exception e) {
            log.error("❌ Failed to process review ID: {} | Error: {}", review.getReviewId(), e.getMessage());
        }
    }

    private boolean shouldTriggerAlert(Review review) {
        if ("negative".equalsIgnoreCase(review.getSentiment())) return true;
        if (review.getScore() != null && review.getScore() < 0.4) return true;

        String feedback = review.getFeedback() != null ? review.getFeedback().toLowerCase() : "";
        return feedback.contains("delay") || feedback.contains("broken") || feedback.contains("bad");
    }

    // Run automatically every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void scheduledProcessing() {
        log.info("Running scheduled review processing...");
        processAllPending();
    }
}
