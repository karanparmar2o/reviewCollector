package com.ReviewCollector.reviewCollector.controller;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.model.Review;
import com.ReviewCollector.reviewCollector.repository.CompanyRepository;
import com.ReviewCollector.reviewCollector.repository.ReviewRepository;
import com.ReviewCollector.reviewCollector.service.ReviewProcessorService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@AllArgsConstructor
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewRepository repository;
    private final ReviewProcessorService processor;
    private final CompanyRepository companyRepository;

    // ============================
    // 1️⃣ Collect new reviews
    // ============================
    @PostMapping("/collect")
    public ResponseEntity<?> collectReview(@RequestBody Review review) {
        // 🧩 Step 1: Validate Company
        if (review.getCompany() == null || review.getCompany().getCompanyId() == null) {
            return ResponseEntity.badRequest().body("❌ Company information is required (company.id)");
        }

        // 🧩 Step 2: Check if company exists
        Optional<Company> existingCompany = companyRepository.findById(review.getCompany().getCompanyId());
        if (existingCompany.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Company not found for ID: " + review.getCompany().getCompanyId());
        }

        // 🧩 Step 3: Basic field validation
        if (review.getFeedback() == null || review.getFeedback().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Feedback text cannot be empty");
        }
        if (review.getRating() == null || review.getRating() < 1 || review.getRating() > 5) {
            return ResponseEntity.badRequest().body("❌ Rating must be between 1 and 5");
        }

        // 🧩 Step 4: Set defaults
        review.setCompany(existingCompany.get());
        review.setStatus("pending_analysis");
        review.setTimestamp(LocalDateTime.now());

        // 🧩 Step 5: Save
        repository.save(review);

        return ResponseEntity.ok("✅ Review collected successfully for " + existingCompany.get().getName());
    }

    // ============================
    // 2️⃣ Get all reviews
    // ============================
    @GetMapping
    public List<Review> list() {
        return repository.findAll();
    }

    // ============================
    // 3️⃣ Process all pending reviews
    // ============================
    @PostMapping("/process")
    public ResponseEntity<String> processAll() {
        processor.processAllPending();
        return ResponseEntity.ok("✅ Review processing started/completed");
    }

    // ============================
    // 4️⃣ Process one specific review
    // ============================
    @PostMapping("/process/{id}")
    public ResponseEntity<String> processOne(@PathVariable Long id) {
        boolean processed = processor.processById(id);
        if (processed)
            return ResponseEntity.ok("✅ Review processed successfully!");
        return ResponseEntity.notFound().build();
    }
}
