package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.Sector;
import com.ReviewCollector.reviewCollector.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SectorRepository extends JpaRepository<Sector, Long> {
    Optional<Sector> findByCompanyAndName(Company company, String name);
}
