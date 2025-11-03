package com.ReviewCollector.reviewCollector.controller;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.repository.CompanyRepository;
import com.ReviewCollector.reviewCollector.service.CompanyAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/company")
public class CompanyAnalysisController {

    private final CompanyRepository companyRepository;
    private final CompanyAnalysisService analysisService;

    @PostMapping("/{id}/analyze")
    public ResponseEntity<String> analyzeCompany(@PathVariable Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        
        analysisService.analyzeCompanyReviews(company);
        
        return ResponseEntity.ok("✅ Analysis triggered for company: " + company.getName());
    }
}
