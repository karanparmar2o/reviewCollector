package com.ReviewCollector.reviewCollector.model;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "analyzed_at", nullable = false)
    private LocalDateTime analyzedAt;

    @Column(name = "overall_sentiment", nullable = false)
    private Double overallSentiment;

    @Column(name = "trend_summary", columnDefinition = "TEXT")
    private String trendSummary;

    // Store as JSON string
    @Column(name = "general_insights", columnDefinition = "TEXT")
    private String generalInsightsJson;

    @Column(name = "analysis_json", columnDefinition = "TEXT")
    private String analysisJson;

    // ✅ FIX: Add @Builder.Default to initialize collections
    @OneToMany(mappedBy = "companyAnalysis", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SectorAnalysis> sectors = new ArrayList<>();

    @OneToMany(mappedBy = "companyAnalysis", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TopicAnalysis> topics = new ArrayList<>();

    // Helper methods for general insights
    @Transient
    public List<String> getGeneralInsights() {
        if (generalInsightsJson == null || generalInsightsJson.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(generalInsightsJson, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void setGeneralInsights(List<String> insights) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.generalInsightsJson = mapper.writeValueAsString(insights);
        } catch (Exception e) {
            this.generalInsightsJson = "[]";
        }
    }
}