package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.Review;
import com.ReviewCollector.reviewCollector.model.ReviewAction;
import com.ReviewCollector.reviewCollector.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewActionRepository extends JpaRepository<ReviewAction, Long> {
    List<ReviewAction> findByReview(Review review);
    List<ReviewAction> findByUser(User user);
}
