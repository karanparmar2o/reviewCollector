package com.ReviewCollector.reviewCollector.model;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "topic_analysis")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopicAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_analysis_id", nullable = false)
    private CompanyAnalysis companyAnalysis;

    @Column(name = "topic_name", nullable = false)
    private String topicName;

    @Column(name = "average_sentiment", nullable = false)
    private Double averageSentiment;

    @Column(name = "count_of_positive_reviews", nullable = false)
    private Integer countOfPositiveReviews;

    @Column(name = "count_of_negative_reviews", nullable = false)
    private Integer countOfNegativeReviews;

    // Store reviews as JSON strings
    @Column(name = "positive_reviews", columnDefinition = "TEXT")
    private String positiveReviewsJson;

    @Column(name = "negative_reviews", columnDefinition = "TEXT")
    private String negativeReviewsJson;

    // Helper methods
    @Transient
    public List<String> getPositiveReviews() {
        if (positiveReviewsJson == null || positiveReviewsJson.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(positiveReviewsJson, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void setPositiveReviews(List<String> reviews) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.positiveReviewsJson = mapper.writeValueAsString(reviews);
        } catch (Exception e) {
            this.positiveReviewsJson = "[]";
        }
    }

    @Transient
    public List<String> getNegativeReviews() {
        if (negativeReviewsJson == null || negativeReviewsJson.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(negativeReviewsJson, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void setNegativeReviews(List<String> reviews) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.negativeReviewsJson = mapper.writeValueAsString(reviews);
        } catch (Exception e) {
            this.negativeReviewsJson = "[]";
        }
    }
}