package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.model.*;
import com.ReviewCollector.reviewCollector.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewAssignmentService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ReviewAssignmentRepository assignmentRepository;

    /**
     * Assign a staff user to handle a review.
     * Only COMPANY_ADMIN of the same company or SUPER_ADMIN can assign.
     */
    @Transactional
    public ReviewAssignment assignStaffToReview(Long actingUserId, Long reviewId, Long staffUserId) {
        User acting = userRepository.findById(actingUserId)
                .orElseThrow(() -> new RuntimeException("Acting user not found"));

        User staff = userRepository.findById(staffUserId)
                .orElseThrow(() -> new RuntimeException("Staff user not found"));

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (staff.getRole() != Role.STAFF) {
            throw new RuntimeException("Assigned user is not a staff member");
        }

        // Check permissions: SUPER_ADMIN can assign globally. COMPANY_ADMIN can assign only within their company.
        if (acting.getRole() == Role.SUPER_ADMIN) {
            // allowed
        } else if (acting.getRole() == Role.COMPANY_ADMIN) {
            // ensure company matches
            if (acting.getCompany() == null || review.getCompany() == null
                    || !acting.getCompany().getCompanyId().equals(review.getCompany().getCompanyId())) {
                throw new RuntimeException("Company admin can only assign reviews for their own company");
            }
        } else {
            throw new RuntimeException("Only SUPER_ADMIN or COMPANY_ADMIN can assign staff to reviews");
        }

        ReviewAssignment assignment = ReviewAssignment.builder()
                .review(review)
                .assignedBy(acting)
                .assignedTo(staff)
                .build();

        return assignmentRepository.save(assignment);
    }

    public List<ReviewAssignment> getAssignmentsForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return assignmentRepository.findByAssignedTo(user);
    }

    public List<ReviewAssignment> getAssignmentsForReview(Long reviewId) {
        Review r = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        return assignmentRepository.findByReview(r);
    }
}
