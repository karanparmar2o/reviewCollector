package com.ReviewCollector.reviewCollector.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "company_analysis")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private LocalDateTime analyzedAt;

    @Column(nullable = false)
    private Double overallSentiment;

    @Column(columnDefinition = "TEXT")
    private String analysisJson;
}
