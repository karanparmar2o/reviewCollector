package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.CompanyAnalysis;
import com.ReviewCollector.reviewCollector.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyAnalysisRepository extends JpaRepository<CompanyAnalysis, Long> {

    // Find latest analysis by Company entity
    Optional<CompanyAnalysis> findTopByCompanyOrderByAnalyzedAtDesc(Company company);

    // Find all analyses by Company entity (ordered by most recent first)
    List<CompanyAnalysis> findByCompanyOrderByAnalyzedAtDesc(Company company);

    // Find all analyses by company ID (ordered by most recent first)
    List<CompanyAnalysis> findByCompany_CompanyIdOrderByAnalyzedAtDesc(Long companyId);

    // Find latest analysis by company ID
    Optional<CompanyAnalysis> findTopByCompany_CompanyIdOrderByAnalyzedAtDesc(Long companyId);

    // Optional: Get count of analyses for a company
    long countByCompany(Company company);

    // Optional: Check if analysis exists for company
    boolean existsByCompany(Company company);

    // Optional: Custom query to fetch with sectors and topics eagerly (avoids N+1 problem)
    @Query("SELECT DISTINCT ca FROM CompanyAnalysis ca " +
            "LEFT JOIN FETCH ca.sectors " +
            "LEFT JOIN FETCH ca.topics " +
            "WHERE ca.company = :company " +
            "ORDER BY ca.analyzedAt DESC")
    List<CompanyAnalysis> findByCompanyWithDetails(@Param("company") Company company);
}