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

    // ✅ Create new suggestion for a sector under a company
    @Transactional
    public Suggestion createSuggestion(String content, String sectorName, String priority, Company company, SectorAnalysis sectorAnalysis) {
        Suggestion suggestion = Suggestion.builder()
                .content(content)
                .sectorName(sectorName)
                .priority(priority)
                .status("OPEN")
                .company(company)
                .sectorAnalysis(sectorAnalysis)
                .build();

        return suggestionRepository.save(suggestion);
    }

    // ✅ Assign a suggestion to a staff user
    @Transactional
    public Suggestion assignToStaff(Long suggestionId, Long userId) {
        Suggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));

        User staff = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (staff.getRole() != Role.STAFF) {
            throw new RuntimeException("Only staff members can be assigned suggestions");
        }

        suggestion.setStatus("IN_PROGRESS");
        suggestion.setUpdatedAt(LocalDateTime.now());

        return suggestionRepository.save(suggestion);
    }

    // ✅ Mark suggestion as resolved
    @Transactional
    public Suggestion markAsResolved(Long suggestionId) {
        Suggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));

        suggestion.setStatus("RESOLVED");
        suggestion.setUpdatedAt(LocalDateTime.now());

        return suggestionRepository.save(suggestion);
    }

    // ✅ Fetch active (open/in-progress) suggestions for a company
    public List<Suggestion> getActiveSuggestionsByCompany(Company company) {
        return suggestionRepository.findByCompanyAndStatusNot(company, "RESOLVED");
    }

    // ✅ Fetch all suggestions for a specific sector under a company
    public List<Suggestion> getSuggestionsByCompanyAndSector(Company company, String sectorName) {
        return suggestionRepository.findByCompanyAndSectorName(company, sectorName);
    }

    // ✅ Fetch all suggestions for a company
    public List<Suggestion> getAllSuggestionsByCompany(Company company) {
        return suggestionRepository.findByCompany(company);
    }

}
