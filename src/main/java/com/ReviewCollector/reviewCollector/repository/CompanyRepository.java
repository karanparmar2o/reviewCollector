package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
}
