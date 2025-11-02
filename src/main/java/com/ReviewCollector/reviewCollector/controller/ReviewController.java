package com.ReviewCollector.reviewCollector.controller;

import com.ReviewCollector.reviewCollector.model.Review;
import com.ReviewCollector.reviewCollector.repository.ReviewRepository;
import com.ReviewCollector.reviewCollector.service.ReviewProcessorService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewRepository repository;
    private final ReviewProcessorService processor;

    // ============================
    // 1️⃣ Collect new reviews
    // ============================
    @PostMapping("/collect")
    public ResponseEntity<String> collectReview(@RequestBody Review review) {
        review.setStatus("pending_analysis");
        review.setTimestamp(LocalDateTime.now());
        repository.save(review);
        return ResponseEntity.ok("✅ Review collected successfully!");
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
