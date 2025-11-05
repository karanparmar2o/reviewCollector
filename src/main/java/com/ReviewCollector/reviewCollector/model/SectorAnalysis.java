package com.ReviewCollector.reviewCollector.model;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sector_analysis")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SectorAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_analysis_id", nullable = false)
    private CompanyAnalysis companyAnalysis;

    @Column(name = "sector_name", nullable = false)
    private String sectorName;

    @Column(columnDefinition = "TEXT")
    private String trend;

    @Column(name = "average_sentiment", nullable = false)
    private Double averageSentiment;

    // Store suggestions as JSON string
    @Column(name = "suggestions", columnDefinition = "TEXT")
    private String suggestionsJson;

    // Helper methods
    @Transient
    public List<String> getSuggestions() {
        if (suggestionsJson == null || suggestionsJson.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(suggestionsJson, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void setSuggestions(List<String> suggestions) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.suggestionsJson = mapper.writeValueAsString(suggestions);
        } catch (Exception e) {
            this.suggestionsJson = "[]";
        }
    }
}