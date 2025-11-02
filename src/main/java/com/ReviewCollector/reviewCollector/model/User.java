package com.ReviewCollector.reviewCollector.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;

import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "users") // "user" is reserved in some SQL dialects
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    private String username;
    private String email;
    @Column(name = "password_hash")
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role; // SUPER_ADMIN, COMPANY_ADMIN, STAFF

    @ManyToOne
    @JsonBackReference("company-users")
    @JoinColumn(name = "company_id")
    private Company company;
}
