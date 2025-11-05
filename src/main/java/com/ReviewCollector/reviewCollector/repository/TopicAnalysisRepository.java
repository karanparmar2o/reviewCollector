package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.TopicAnalysis;
import com.ReviewCollector.reviewCollector.model.CompanyAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicAnalysisRepository extends JpaRepository<TopicAnalysis, Long> {

    // Find all topics for a specific analysis
    List<TopicAnalysis> findByCompanyAnalysis(CompanyAnalysis companyAnalysis);

    // Find topics ordered by sentiment (highest first)
    List<TopicAnalysis> findByCompanyAnalysisIdOrderByAverageSentimentDesc(Long analysisId);

    // Find topics ordered by sentiment (lowest first)
    List<TopicAnalysis> findByCompanyAnalysisIdOrderByAverageSentimentAsc(Long analysisId);

    // Optional: Find specific topic by name
    Optional<TopicAnalysis> findByCompanyAnalysisAndTopicName(
            CompanyAnalysis companyAnalysis,
            String topicName
    );

    // Optional: Find topics with most negative feedback
    @Query("SELECT ta FROM TopicAnalysis ta WHERE ta.companyAnalysis.id = :analysisId " +
            "ORDER BY ta.countOfNegativeReviews DESC")
    List<TopicAnalysis> findTopicsWithMostNegativeFeedback(Long analysisId);

    // Optional: Find topics with most positive feedback
    @Query("SELECT ta FROM TopicAnalysis ta WHERE ta.companyAnalysis.id = :analysisId " +
            "ORDER BY ta.countOfPositiveReviews DESC")
    List<TopicAnalysis> findTopicsWithMostPositiveFeedback(Long analysisId);

    // Optional: Find topics below sentiment threshold
    List<TopicAnalysis> findByCompanyAnalysisIdAndAverageSentimentLessThan(
            Long analysisId,
            Double threshold
    );

    // Optional: Count topics by analysis
    long countByCompanyAnalysisId(Long analysisId);
}