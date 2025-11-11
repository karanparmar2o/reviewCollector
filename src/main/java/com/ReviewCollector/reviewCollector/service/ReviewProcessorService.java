package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.client.SentimentClient;
import com.ReviewCollector.reviewCollector.model.*;
import com.ReviewCollector.reviewCollector.repository.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class ReviewProcessorService {

    private final ReviewRepository reviewRepository;
    private final SentimentClient sentimentClient;
    private final AlertService alertService;
    private final SuggestionService suggestionService;
    private final SectorRepository sectorRepository;
    private final CompanyRepository companyRepository;

    public void processAllPending() {
        List<Review> pending = reviewRepository.findByStatus("pending_analysis");

        if (pending.isEmpty()) {
            log.info("No pending reviews to process");
            return;
        }

        log.info("Processing {} pending reviews", pending.size());
        pending.forEach(this::process);
    }

    public boolean processById(Long id) {
        return reviewRepository.findById(id)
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

            // ✅ Handle sector creation / mapping
            if (review.getCompany() != null && result.getAlert() != null) {
                String sectorName = result.getAlert().trim();
                System.out.println("sector is this"+sectorName);
                Company company = review.getCompany();

                Optional<Sector> existingSector = sectorRepository.findByCompanyAndName(company,sectorName);
                Sector sector = existingSector.orElseGet(() -> {
                    Sector newSector = new Sector();
                    newSector.setName(sectorName);
                    newSector.setCompany(company);
                    return sectorRepository.save(newSector);
                });

                // If Review has a sector field, set it here (if you added it)
                // review.setSector(sector);
                log.info("🏷️ Sector '{}' linked to company '{}'", sector.getName(), company.getName());
            }

            reviewRepository.save(review);

            if (shouldTriggerAlert(review)) {
                alertService.triggerAlert(review);

                suggestionService.createSuggestion(
                        String.format("Urgent attention needed for negative review from %s. Score: %s",
                                review.getUsername(), review.getScore()),
                        result.getAlert() != null ? result.getAlert().trim() : "General", // sector name
                        "HIGH",
                        review.getCompany(),
                        null // sectorAnalysis (if not linking yet)
                );

            } else if (review.getFeedback() != null &&
                    review.getFeedback().toLowerCase().matches(".*(improve|could be better|suggestion).*")) {

                suggestionService.createSuggestion(
                        String.format("Customer feedback for improvement from %s: %s",
                                review.getUsername(), review.getFeedback()),
                        result.getAlert() != null ? result.getAlert().trim() : "General",
                        "MEDIUM",
                        review.getCompany(),
                        null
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

    @Scheduled(fixedRate = 300000)
    public void scheduledProcessing() {
        log.info("Running scheduled review processing...");
        processAllPending();
    }
}
