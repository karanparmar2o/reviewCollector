package com.ReviewCollector.reviewCollector.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sectors")
public class Sector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sector_id")
    private Long id;

    @Column(name = "sector_name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;
}
