package com.ReviewCollector.reviewCollector.controller;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.repository.CompanyRepository;
import com.ReviewCollector.reviewCollector.service.CompanyAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/company")
public class CompanyAnalysisController {

    private final CompanyRepository companyRepository;
    private final CompanyAnalysisService analysisService;

    /**
     * Triggers company analysis and returns FastAPI response.
     */
    @PostMapping("/{id}/analyze")
    public ResponseEntity<Map<String, Object>> analyzeCompany(@PathVariable Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with id: " + id));

        // ✅ Call the service and get the FastAPI response map
        Map<String, Object> analysisResponse = analysisService.analyzeCompanyReviews(company);

        // ✅ Return the same JSON that FastAPI sent back
        return ResponseEntity.ok(analysisResponse);
    }
}
