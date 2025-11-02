package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.model.*;
import com.ReviewCollector.reviewCollector.repository.SuggestionRepository;
import com.ReviewCollector.reviewCollector.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class SuggestionService {
    private final SuggestionRepository suggestionRepository;
    private final UserRepository userRepository;

    @Transactional
    public Suggestion createSuggestion(Review review, String content, String priority) {
        Suggestion suggestion = Suggestion.builder()
                .review(review)
                .company(review.getCompany())
                .content(content)
                .priority(priority)
                .status("OPEN")
                .build();
        
        return suggestionRepository.save(suggestion);
    }

    @Transactional
    public Suggestion assignToStaff(Long suggestionId, Long userId) {
        Suggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));
        
        User staff = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (staff.getRole() != Role.STAFF) {
            throw new RuntimeException("Suggestions can only be assigned to staff members");
        }

        suggestion.setAssignedTo(staff);
        suggestion.setStatus("IN_PROGRESS");
        
        return suggestionRepository.save(suggestion);
    }

    @Transactional
    public Suggestion markAsHandled(Long suggestionId, Long staffId, String resolution) {
        Suggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));
        
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!suggestion.getAssignedTo().equals(staff)) {
            throw new RuntimeException("Only assigned staff can mark suggestions as handled");
        }

        suggestion.setStatus("HANDLED");
        suggestion.setHandledBy(staff);
        suggestion.setHandledAt(LocalDateTime.now());
        suggestion.setResolution(resolution);
        
        return suggestionRepository.save(suggestion);
    }

    @Transactional
    public Suggestion reviewHandledSuggestion(Long suggestionId, Long adminId, boolean approved) {
        Suggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));
        
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (admin.getRole() != Role.COMPANY_ADMIN) {
            throw new RuntimeException("Only company admins can review suggestions");
        }

        suggestion.setStatus(approved ? "REVIEWED" : "IN_PROGRESS");
        suggestion.setReviewedAt(approved ? LocalDateTime.now() : null);
        
        if (!approved) {
            suggestion.setHandledAt(null);
            suggestion.setHandledBy(null);
        }
        
        return suggestionRepository.save(suggestion);
    }

    public List<Suggestion> getPendingReviewForCompany(Company company) {
        return suggestionRepository.findPendingReview(company);
    }

    public List<Suggestion> getActiveSuggestionsForStaff(User staff) {
        return suggestionRepository.findActiveSuggestions(staff);
    }
}