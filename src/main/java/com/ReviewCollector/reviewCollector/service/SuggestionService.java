package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.DTO.SuggestionDTO;
import com.ReviewCollector.reviewCollector.model.*;
import com.ReviewCollector.reviewCollector.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SuggestionService {

    private final SuggestionRepository suggestionRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;

    // -----------------------------
    // CREATE Suggestion
    // -----------------------------
    @Transactional
    public Suggestion createSuggestion(String content, String sectorName, String priority, Company company, SectorAnalysis sectorAnalysis) {
        Suggestion suggestion = Suggestion.builder()
                .content(content)
                .sectorName(sectorName)
                .priority(priority != null ? priority : "MEDIUM")
                .status("NEW")
                .company(company)
                .sectorAnalysis(sectorAnalysis)
                .build();
        return suggestionRepository.save(suggestion);
    }

    // -----------------------------
    // ASSIGN Suggestion to a Staff
    // -----------------------------
    @Transactional
    public Suggestion assignSuggestion(Long actingUserId, Long suggestionId, Long assignedToUserId) {
        User actingUser = userRepository.findById(actingUserId)
                .orElseThrow(() -> new RuntimeException("Acting user not found"));
        User assignedTo = userRepository.findById(assignedToUserId)
                .orElseThrow(() -> new RuntimeException("Assigned user not found"));
        Suggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));

        // Role checks
        if (actingUser.getRole() == Role.SUPER_ADMIN) {
            // can assign anyone
        } else if (actingUser.getRole() == Role.COMPANY_ADMIN) {
            if (actingUser.getCompany() == null || suggestion.getCompany() == null ||
                    !actingUser.getCompany().getCompanyId().equals(suggestion.getCompany().getCompanyId())) {
                throw new RuntimeException("Company admin can only assign within their own company");
            }
        } else {
            throw new RuntimeException("Only SUPER_ADMIN or COMPANY_ADMIN can assign suggestions");
        }

        suggestion.setAssignedTo(assignedTo);
        suggestion.setStatus("IN_PROGRESS");
        return suggestionRepository.save(suggestion);
    }

    // -----------------------------
    // UPDATE STATUS
    // -----------------------------
    @Transactional
    public Suggestion updateStatus(Long actingUserId, Long suggestionId, String newStatus) {
        User actingUser = userRepository.findById(actingUserId)
                .orElseThrow(() -> new RuntimeException("Acting user not found"));
        Suggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));

        // Role-based rules
        if (actingUser.getRole() == Role.SUPER_ADMIN) {
            // allowed
        } else if (actingUser.getRole() == Role.COMPANY_ADMIN) {
            if (!sameCompany(actingUser, suggestion)) {
                throw new RuntimeException("Company admin can only modify suggestions from their company");
            }
        } else if (actingUser.getRole() == Role.STAFF) {
            if (suggestion.getAssignedTo() == null ||
                    !suggestion.getAssignedTo().getUserId().equals(actingUser.getUserId())) {
                throw new RuntimeException("Staff can only update their assigned suggestions");
            }
        } else {
            throw new RuntimeException("Unauthorized role for status update");
        }

        suggestion.setStatus(newStatus);
        suggestion.setUpdatedAt(LocalDateTime.now());
        return suggestionRepository.save(suggestion);
    }

    // -----------------------------
    // MARK RESOLVED
    // -----------------------------
    @Transactional
    public Suggestion resolveSuggestion(Long actingUserId, Long suggestionId, String resolutionNotes) {
        User actingUser = userRepository.findById(actingUserId)
                .orElseThrow(() -> new RuntimeException("Acting user not found"));
        Suggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));

        if (actingUser.getRole() == Role.SUPER_ADMIN) {
            // can mark anything resolved
        } else if (actingUser.getRole() == Role.COMPANY_ADMIN) {
            if (!sameCompany(actingUser, suggestion)) {
                throw new RuntimeException("Company admin can only resolve suggestions from their company");
            }
        } else if (actingUser.getRole() == Role.STAFF) {
            if (suggestion.getAssignedTo() == null ||
                    !suggestion.getAssignedTo().getUserId().equals(actingUser.getUserId())) {
                throw new RuntimeException("Staff can only resolve their assigned suggestions");
            }
        } else {
            throw new RuntimeException("Unauthorized role for resolution");
        }

        suggestion.setStatus("RESOLVED");
        suggestion.setResolvedBy(actingUser);
        suggestion.setResolutionNotes(resolutionNotes);
        suggestion.setUpdatedAt(LocalDateTime.now());

        return suggestionRepository.save(suggestion);
    }

    // -----------------------------
    // FETCH HELPERS
    // -----------------------------
    public List<Suggestion> getSuggestionsByCompany(Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        return suggestionRepository.findByCompany(company);
    }

    public List<Suggestion> getSuggestionsAssignedTo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return suggestionRepository.findByAssignedTo(user);
    }

    // -----------------------------
    // PRIVATE UTIL
    // -----------------------------
    private boolean sameCompany(User user, Suggestion suggestion) {
        return user.getCompany() != null && suggestion.getCompany() != null &&
                user.getCompany().getCompanyId().equals(suggestion.getCompany().getCompanyId());
    }
    public SuggestionDTO toDto(Suggestion suggestion) {
        return SuggestionDTO.builder()
                .id(suggestion.getId())
                .content(suggestion.getContent())
                .sectorName(suggestion.getSectorName())
                .status(suggestion.getStatus())
                .priority(suggestion.getPriority())
                .build();
    }

}
