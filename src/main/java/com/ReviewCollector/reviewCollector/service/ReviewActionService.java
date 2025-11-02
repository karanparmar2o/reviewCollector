package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.model.*;
import com.ReviewCollector.reviewCollector.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewActionService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ReviewActionRepository actionRepository;
    private final ReviewAssignmentRepository assignmentRepository;

    /**
     * Add an action taken by a user on a review.
     * STAFF can add actions only for reviews assigned to them (most recent assignment),
     * COMPANY_ADMIN can add actions for reviews belonging to their company.
     * SUPER_ADMIN cannot modify reviews directly.
     */
    @Transactional
    public ReviewAction addAction(Long actingUserId, Long reviewId, String actionTaken, boolean resolved) {
        User acting = userRepository.findById(actingUserId)
                .orElseThrow(() -> new RuntimeException("Acting user not found"));

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        // Role checks
        if (acting.getRole() == Role.SUPER_ADMIN) {
            throw new RuntimeException("SUPER_ADMIN cannot perform review actions");
        }

        if (acting.getRole() == Role.STAFF) {
            // Ensure the staff is assigned to this review (check most recent assignment)
            var optAssign = assignmentRepository.findTopByReviewOrderByAssignedAtDesc(review);
            if (optAssign.isEmpty() || !optAssign.get().getAssignedTo().getUserId().equals(acting.getUserId())) {
                throw new RuntimeException("Staff is not assigned to this review");
            }
        } else if (acting.getRole() == Role.COMPANY_ADMIN) {
            // ensure admin belongs to same company
            if (acting.getCompany() == null || review.getCompany() == null ||
                    !acting.getCompany().getCompanyId().equals(review.getCompany().getCompanyId())) {
                throw new RuntimeException("Company admin can act only on reviews for their company");
            }
        }

        ReviewAction action = ReviewAction.builder()
                .review(review)
                .user(acting)
                .actionTaken(actionTaken)
                .resolved(resolved)
                .resolvedAt(resolved ? LocalDateTime.now() : null)
                .build();

        return actionRepository.save(action);
    }

    public List<ReviewAction> getActionsForReview(Long reviewId) {
        Review r = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        return actionRepository.findByReview(r);
    }

    public List<ReviewAction> getActionsForUser(Long userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return actionRepository.findByUser(u);
    }

    @Transactional
    public ReviewAction markActionResolved(Long actingUserId, Long actionId) {
        User acting = userRepository.findById(actingUserId)
                .orElseThrow(() -> new RuntimeException("Acting user not found"));

        ReviewAction action = actionRepository.findById(actionId)
                .orElseThrow(() -> new RuntimeException("Action not found"));

        // Only staff who performed the action or company admin of the company can mark resolved
        if (acting.getRole() == Role.SUPER_ADMIN) {
            throw new RuntimeException("SUPER_ADMIN cannot mark review actions resolved");
        }

        boolean allowed = false;
        if (acting.getRole() == Role.STAFF) {
            if (action.getUser().getUserId().equals(acting.getUserId())) allowed = true;
        }
        if (acting.getRole() == Role.COMPANY_ADMIN) {
            if (acting.getCompany() != null && action.getReview().getCompany() != null &&
                    acting.getCompany().getCompanyId().equals(action.getReview().getCompany().getCompanyId())) {
                allowed = true;
            }
        }

        if (!allowed) throw new RuntimeException("Not authorized to mark this action resolved");

        action.setResolved(true);
        action.setResolvedAt(LocalDateTime.now());

        return actionRepository.save(action);
    }
}
