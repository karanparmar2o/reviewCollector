package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.Suggestion;
import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SuggestionRepository extends JpaRepository<Suggestion, Long> {
    List<Suggestion> findByCompany(Company company);
    List<Suggestion> findByCompanyAndSectorName(Company company, String sectorName);
    List<Suggestion> findByCompanyAndStatusNot(Company company, String status);
    List<Suggestion> findByAssignedTo(User user);

}
