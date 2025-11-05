package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.SectorAnalysis;
import com.ReviewCollector.reviewCollector.model.CompanyAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectorAnalysisRepository extends JpaRepository<SectorAnalysis, Long> {

    // Find all sectors for a specific analysis
    List<SectorAnalysis> findByCompanyAnalysis(CompanyAnalysis companyAnalysis);

    // Find specific sector by name in an analysis
    Optional<SectorAnalysis> findByCompanyAnalysisAndSectorName(
            CompanyAnalysis companyAnalysis,
            String sectorName
    );

    // Find sectors ordered by sentiment (highest first)
    List<SectorAnalysis> findByCompanyAnalysisIdOrderByAverageSentimentDesc(Long analysisId);

    // Find sectors ordered by sentiment (lowest first)
    List<SectorAnalysis> findByCompanyAnalysisIdOrderByAverageSentimentAsc(Long analysisId);

    // Optional: Find top N best performing sectors
    @Query("SELECT sa FROM SectorAnalysis sa WHERE sa.companyAnalysis.id = :analysisId " +
            "ORDER BY sa.averageSentiment DESC")
    List<SectorAnalysis> findTopSectorsByAnalysisId(Long analysisId);

    // Optional: Find sectors below a certain sentiment threshold
    List<SectorAnalysis> findByCompanyAnalysisIdAndAverageSentimentLessThan(
            Long analysisId,
            Double threshold
    );

    // Optional: Count sectors by analysis
    long countByCompanyAnalysisId(Long analysisId);
}