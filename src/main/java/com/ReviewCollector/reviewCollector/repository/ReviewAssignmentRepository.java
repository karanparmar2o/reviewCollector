package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.Review;
import com.ReviewCollector.reviewCollector.model.ReviewAssignment;
import com.ReviewCollector.reviewCollector.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewAssignmentRepository extends JpaRepository<ReviewAssignment, Long> {
    List<ReviewAssignment> findByAssignedTo(User user);
    List<ReviewAssignment> findByReview(Review review);
    Optional<ReviewAssignment> findTopByReviewOrderByAssignedAtDesc(Review review);
}
