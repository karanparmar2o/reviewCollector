package com.ReviewCollector.reviewCollector.controller;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.repository.CompanyRepository;
import com.ReviewCollector.reviewCollector.service.CompanyAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/company")
@Slf4j  // ✅ ADD THIS - enables logging
public class CompanyAnalysisController {

    private final CompanyRepository companyRepository;
    private final CompanyAnalysisService analysisService;

    /**
     * Triggers company analysis and returns FastAPI response.
     */
    @PostMapping("/{id}/analyze")
    public ResponseEntity<?> analyzeCompany(@PathVariable Long id) {
        log.info("📊 Received analysis request for company id: {}", id);

        Company company = companyRepository.findById(id).orElse(null);

        if (company == null) {
            log.error("❌ Company with id {} not found in database", id);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "error", "Company not found",
                            "message", "No company exists with id: " + id
                    ));
        }

        log.info("✅ Found company: {} (id: {})", company.getName(), company.getCompanyId());

        try {
            Map<String, Object> analysisResponse = analysisService.analyzeCompanyReviews(company);

            if (analysisResponse.containsKey("error")) {
                log.warn("⚠️ Service returned error: {}", analysisResponse);
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(analysisResponse);
            }

            log.info("✅ Analysis completed successfully");
            return ResponseEntity.ok(analysisResponse);

        } catch (Exception e) {
            log.error("❌❌❌ CAUGHT EXCEPTION IN CONTROLLER ❌❌❌");
            log.error("Exception Type: {}", e.getClass().getName());
            log.error("Exception Message: {}", e.getMessage());
            log.error("Full Stack Trace:", e);

            // Check if it's a transaction exception
            Throwable cause = e.getCause();
            while (cause != null) {
                log.error("  Caused by: {} - {}", cause.getClass().getName(), cause.getMessage());
                cause = cause.getCause();
            }

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Analysis failed",
                            "message", e.getMessage(),
                            "type", e.getClass().getSimpleName()
                    ));
        }
    }
}