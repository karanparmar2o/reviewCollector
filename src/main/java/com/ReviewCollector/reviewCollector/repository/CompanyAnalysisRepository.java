package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.CompanyAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CompanyAnalysisRepository extends JpaRepository<CompanyAnalysis, Long> {
    Optional<CompanyAnalysis> findTopByCompanyOrderByAnalyzedAtDesc(Company company);
}