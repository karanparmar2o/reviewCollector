package com.ReviewCollector.reviewCollector.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonBackReference;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Long ReviewId;

    @Column(length = 50)
    private String source; 

    @Column(length = 100)
    private String username;

    private Integer rating; 

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(length = 20)
    private String sentiment; 

    private Double score; 

    @Column(updatable = false)
    private LocalDateTime timestamp;

    @Column(length = 50)
    private String status; 

    @JsonBackReference("company-reviews")
    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne
    @JoinColumn(name = "sector_id", nullable = true)
    private Sector sector;


    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
        if (status == null) {
            status = "pending_analysis";
        }
    }
}