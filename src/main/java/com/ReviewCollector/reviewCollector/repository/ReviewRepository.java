package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByStatus(String status);

    // Use a Spring Data derived query to return up to 100 most recent reviews for a company with the given status.
    List<Review> findTop100ByCompanyAndStatusOrderByTimestampDesc(Company company, String status);
}
