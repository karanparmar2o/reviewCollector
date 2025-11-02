package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByStatus(String status);
    
    @Query(value = "SELECT r FROM Review r WHERE r.company = ?1 AND r.status = ?2 ORDER BY r.timestamp DESC LIMIT 100")
    List<Review> findByCompanyAndStatus(Company company, String status);
}
