package com.ReviewCollector.reviewCollector.controller;

import com.ReviewCollector.reviewCollector.DTO.SuggestionDTO;
import com.ReviewCollector.reviewCollector.model.Suggestion;
import com.ReviewCollector.reviewCollector.service.SuggestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/suggestions")
@RequiredArgsConstructor
public class SuggestionController {

    private final SuggestionService suggestionService;

    // 🔹 Assign suggestion to staff (by SUPER_ADMIN or COMPANY_ADMIN)
    @PostMapping("/{suggestionId}/assign")
    public ResponseEntity<Suggestion> assignSuggestion(
            @PathVariable Long suggestionId,
            @RequestParam Long actingUserId,
            @RequestParam Long assignedToUserId) {

        Suggestion updated = suggestionService.assignSuggestion(actingUserId, suggestionId, assignedToUserId);
        return ResponseEntity.ok(updated);
    }

    // 🔹 Update suggestion status (OPEN, IN_PROGRESS, RESOLVED)
    @PostMapping("/{suggestionId}/status")
    public ResponseEntity<SuggestionDTO> updateStatus(
            @PathVariable Long suggestionId,
            @RequestParam Long actingUserId,
            @RequestParam String newStatus) {

        Suggestion suggestion = suggestionService.updateStatus(suggestionId, actingUserId, newStatus);
        return ResponseEntity.ok(suggestionService.toDto(suggestion));  // returns DTO
    }



    // 🔹 Mark suggestion as resolved (with optional notes)
    @PostMapping("/{suggestionId}/resolve")
    public ResponseEntity<Suggestion> resolveSuggestion(
            @PathVariable Long suggestionId,
            @RequestParam Long actingUserId,
            @RequestBody(required = false) Map<String, String> body) {

        String notes = (body != null) ? body.getOrDefault("notes", null) : null;
        Suggestion resolved = suggestionService.resolveSuggestion(actingUserId, suggestionId, notes);
        return ResponseEntity.ok(resolved);
    }

    // 🔹 Get all suggestions for a company
    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<Suggestion>> getSuggestionsByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(suggestionService.getSuggestionsByCompany(companyId));
    }

    // 🔹 Get all suggestions assigned to a staff
    @GetMapping("/assigned/{userId}")
    public ResponseEntity<List<Suggestion>> getSuggestionsAssignedTo(@PathVariable Long userId) {
        return ResponseEntity.ok(suggestionService.getSuggestionsAssignedTo(userId));
    }
}
