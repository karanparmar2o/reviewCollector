package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.Suggestion;
import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SuggestionRepository extends JpaRepository<Suggestion, Long> {
    List<Suggestion> findByCompanyAndStatus(Company company, String status);
    List<Suggestion> findByAssignedToAndStatus(User user, String status);
    List<Suggestion> findByHandledByAndStatus(User user, String status);
    
    @Query("SELECT s FROM Suggestion s WHERE s.company = ?1 AND s.status = 'HANDLED' AND s.reviewedAt IS NULL")
    List<Suggestion> findPendingReview(Company company);
    
    @Query("SELECT s FROM Suggestion s WHERE s.assignedTo = ?1 AND s.status IN ('OPEN', 'IN_PROGRESS')")
    List<Suggestion> findActiveSuggestions(User user);
}