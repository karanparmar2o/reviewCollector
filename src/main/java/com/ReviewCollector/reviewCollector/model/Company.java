package com.ReviewCollector.reviewCollector.model;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.List;

@Entity
@Table(name = "companies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "company_id")
    private Long companyId;

    @Column(name = "company_name", nullable = false)
    private String name;

    // existing DB has a `sector` varchar column; keep it for compatibility
    private String sector;

    // description column may not exist in older schemas — ensure DB migration adds it
    private String description;

    @JsonManagedReference("company-users")
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL)
    private List<User> users;

    @JsonManagedReference("company-reviews")
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL)
    private List<Review> reviews;
}
