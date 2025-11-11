package com.ReviewCollector.reviewCollector.controller;

import com.ReviewCollector.reviewCollector.model.Suggestion;
import com.ReviewCollector.reviewCollector.service.SuggestionService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/suggestions")
@AllArgsConstructor
public class SuggestionController {
    private final SuggestionService suggestionService;

    @PostMapping("/{suggestionId}/assign")
    public ResponseEntity<Suggestion> assignSuggestion(
            @PathVariable Long suggestionId,
            @RequestParam Long staffId) {
        return ResponseEntity.ok(suggestionService.assignToStaff(suggestionId, staffId));
    }
//
//    @PostMapping("/{suggestionId}/handle")
//    public ResponseEntity<Suggestion> handleSuggestion(
//            @PathVariable Long suggestionId,
//            @RequestParam Long staffId,
//            @RequestBody Map<String, String> payload) {
//        return ResponseEntity.ok(suggestionService.markAsHandled(
//                suggestionId,
//                staffId,
//                payload.get("resolution")));
//    }

//    @PostMapping("/{suggestionId}/review")
//    public ResponseEntity<Suggestion> reviewSuggestion(
//            @PathVariable Long suggestionId,
//            @RequestParam Long adminId,
//            @RequestParam boolean approved) {
//        return ResponseEntity.ok(suggestionService.reviewHandledSuggestion(
//                suggestionId,
//                adminId,
//                approved));
//    }

//    @GetMapping("/company/{companyId}/pending-review")
//    public ResponseEntity<List<Suggestion>> getPendingReview(@PathVariable Long companyId) {
//        // Note: You'll need to fetch the company first in a real implementation
//        return ResponseEntity.ok(suggestionService.getPendingReviewForCompany(null));
//    }
//
//    @GetMapping("/staff/{staffId}/active")
//    public ResponseEntity<List<Suggestion>> getActiveSuggestions(@PathVariable Long staffId) {
//        // Note: You'll need to fetch the user first in a real implementation
//        return ResponseEntity.ok(suggestionService.getActiveSuggestionsForStaff(null));
//    }
}