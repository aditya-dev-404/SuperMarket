package com.aditya.supermarket.review.service;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.common.exception.ResourceNotFoundException;
import com.aditya.supermarket.review.dto.AdminReviewResponse;
import com.aditya.supermarket.review.dto.ReviewVisibility;
import com.aditya.supermarket.review.entity.Review;
import com.aditya.supermarket.review.repository.ReviewModerationQueryRepository;
import com.aditya.supermarket.review.repository.ReviewRepository;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminReviewService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ReviewRepository reviewRepository;
    private final ReviewModerationQueryRepository moderationQueryRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public PagedResponse<AdminReviewResponse> list(
        Long productId, ReviewVisibility visibility, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        var content =
            moderationQueryRepository.findForAdmin(
                productId, visibility, safeSize, (long) safePage * safeSize);
        long total = moderationQueryRepository.countForAdmin(productId, visibility);
        return PagedResponse.of(content, safePage, safeSize, total);
    }

    /**
     * Soft-deletes a review: the row stays (with who removed it and why) and keeps blocking a new
     * review from the same customer, while the product's rating and count are recalculated.
     */
    @Transactional
    public void remove(Long adminId, Long reviewId, String reason) {
        Review review =
            reviewRepository
                .findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        reviewRepository.lockProductStatus(review.getProductId());
        if (review.isDeleted()) {
            throw new BusinessRuleException("This review has already been removed");
        }
        review.softDelete(adminId, reason.trim(), clock.instant());
        reviewRepository.recalculateProductRating(review.getProductId());
    }
}
