package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.model.Review;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class AlertService {
    private static final Logger logger = LoggerFactory.getLogger(AlertService.class);
    private final Path alertsDir;

    public AlertService(@Value("${alerts.output.dir:build/alerts}") String alertsOutputDir) {
        this.alertsDir = Paths.get(alertsOutputDir);
        try {
            Files.createDirectories(alertsDir);
        } catch (IOException e) {
            logger.warn("Could not create alerts directory {}: {}", alertsDir, e.getMessage());
        }
    }

    public void triggerAlert(Review review) {
        sendImmediateAlert(review);
    }

    private void sendImmediateAlert(Review review) {
        String base = String.format("alert-%s-%d", review.getReviewId(), System.currentTimeMillis());
        writeAlertFile(base + "-email.txt", buildEmailBody(review));
        writeAlertFile(base + "-sms.txt", buildSmsBody(review));
        writeAlertFile(base + "-slack.txt", buildSlackBody(review));
        writeAlertFile(base + "-ticket.txt", buildTicketBody(review));

        logger.warn("��� Immediate alert triggered for review {} (sentiment={}, score={})", 
                   review.getReviewId(), review.getSentiment(), review.getScore());
    }

    private String buildEmailBody(Review r) {
        return String.format("To: manager@example.com\nSubject: Urgent - negative review %s\n\nReview: %s\nUser: %s\nSource: %s\nScore: %s\nTime: %s\n",
                r.getReviewId(), r.getFeedback(), r.getUsername(), r.getSource(), r.getScore(), r.getTimestamp());
    }

    private String buildSmsBody(Review r) {
        return String.format("ALERT: Negative review %s from %s. Score:%s", 
                           r.getReviewId(), r.getSource(), r.getScore());
    }

    private String buildSlackBody(Review r) {
        return String.format("[PRIORITY] Negative review (%s) by %s on %s: %s", 
                           r.getReviewId(), r.getUsername(), r.getSource(), r.getFeedback());
    }

    private String buildTicketBody(Review r) {
        return String.format("Create ticket: Review %s\nPriority: P0\nSummary: Negative review from %s\nDetails:\n%s\n", 
                           r.getReviewId(), r.getSource(), r.getFeedback());
    }

    private void writeAlertFile(String fileName, String contents) {
        try {
            Path p = alertsDir.resolve(fileName);
            Files.write(p, contents.getBytes(StandardCharsets.UTF_8));
            logger.info("��� Wrote alert file {}", p.toAbsolutePath());
        } catch (IOException e) {
            logger.error("❌ Failed to write alert file {}: {}", fileName, e.getMessage());
        }
    }
}
