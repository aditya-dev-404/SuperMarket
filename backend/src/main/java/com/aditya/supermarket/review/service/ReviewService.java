package com.aditya.supermarket.review.service;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.common.exception.DuplicateResourceException;
import com.aditya.supermarket.common.exception.ResourceNotFoundException;
import com.aditya.supermarket.review.dto.MyReviewResponse;
import com.aditya.supermarket.review.dto.ReviewEligibilityResponse;
import com.aditya.supermarket.review.dto.ReviewRequest;
import com.aditya.supermarket.review.dto.ReviewResponse;
import com.aditya.supermarket.review.dto.ReviewSummaryResponse;
import com.aditya.supermarket.review.entity.Review;
import com.aditya.supermarket.review.repository.ReviewQueryRepository;
import com.aditya.supermarket.review.repository.ReviewRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private static final String ACTIVE_STATUS = "ACTIVE";
    private static final int MAX_PAGE_SIZE = 50;

    private final ReviewRepository reviewRepository;
    private final ReviewQueryRepository reviewQueryRepository;
    private final Clock clock;

    // ---- public reads -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public PagedResponse<ReviewResponse> listProductReviews(Long productId, int page, int size) {
        requireActiveProduct(productId);
        int safePage = clampPage(page);
        int safeSize = clampSize(size);
        var content =
            reviewQueryRepository.findVisibleByProduct(
                productId, safeSize, (long) safePage * safeSize);
        long total = reviewQueryRepository.countVisibleByProduct(productId);
        return PagedResponse.of(content, safePage, safeSize, total);
    }

    @Transactional(readOnly = true)
    public ReviewSummaryResponse summary(Long productId) {
        requireActiveProduct(productId);
        Map<Integer, Long> breakdown = reviewQueryRepository.countByRating(productId);
        long total = breakdown.values().stream().mapToLong(Long::longValue).sum();
        long ratingSum = breakdown.entrySet().stream().mapToLong(e -> e.getKey() * e.getValue()).sum();
        BigDecimal average =
            total == 0
                ? BigDecimal.ZERO.setScale(2)
                : BigDecimal.valueOf(ratingSum).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
        return new ReviewSummaryResponse(average, total, breakdown);
    }

    // ---- customer writes ----------------------------------------------------------------------

    @Transactional
    public ReviewResponse create(Long userId, Long productId, ReviewRequest request) {
        String status = lockProduct(productId);
        if (!ACTIVE_STATUS.equals(status)) {
            throw productNotFound();
        }
        reviewRepository
            .findByUserIdAndProductId(userId, productId)
            .ifPresent(
                existing -> {
                    if (existing.isDeleted()) {
                        throw new BusinessRuleException(
                            "Your review for this product was removed by a moderator and cannot be replaced");
                    }
                    throw new DuplicateResourceException("You have already reviewed this product");
                });
        if (!reviewQueryRepository.hasDeliveredPurchase(userId, productId)) {
            throw new BusinessRuleException(
                "Only customers who have received this product can review it");
        }

        Review saved =
            reviewRepository.saveAndFlush(
                Review.create(
                    productId, userId, request.rating(), request.title(), request.comment()));
        reviewRepository.recalculateProductRating(productId);
        return loadVisible(saved.getId());
    }

    @Transactional
    public ReviewResponse update(Long userId, Long productId, ReviewRequest request) {
        lockProduct(productId);
        Review review = findOwnVisibleReview(userId, productId);
        review.edit(request.rating(), request.title(), request.comment(), clock.instant());
        reviewRepository.recalculateProductRating(productId);
        return loadVisible(review.getId());
    }

    @Transactional
    public void deleteOwn(Long userId, Long productId) {
        lockProduct(productId);
        Review review = findOwnVisibleReview(userId, productId);
        reviewRepository.delete(review);
        reviewRepository.flush();
        reviewRepository.recalculateProductRating(productId);
    }

    // ---- customer reads -----------------------------------------------------------------------

    @Transactional(readOnly = true)
    public PagedResponse<MyReviewResponse> listMyReviews(Long userId, int page, int size) {
        int safePage = clampPage(page);
        int safeSize = clampSize(size);
        var content =
            reviewQueryRepository.findVisibleByUser(userId, safeSize, (long) safePage * safeSize);
        long total = reviewQueryRepository.countVisibleByUser(userId);
        return PagedResponse.of(content, safePage, safeSize, total);
    }

    @Transactional(readOnly = true)
    public ReviewEligibilityResponse eligibility(Long userId, Long productId) {
        requireActiveProduct(productId);
        return reviewRepository
            .findByUserIdAndProductId(userId, productId)
            .map(
                existing ->
                    existing.isDeleted()
                        ? ReviewEligibilityResponse.removed()
                        : ReviewEligibilityResponse.alreadyReviewed(existing.getId()))
            .orElseGet(
                () ->
                    reviewQueryRepository.hasDeliveredPurchase(userId, productId)
                        ? ReviewEligibilityResponse.eligible()
                        : ReviewEligibilityResponse.notPurchased());
    }

    /** The customer's own visible review of a product (used to prefill the edit form). */
    @Transactional(readOnly = true)
    public ReviewResponse findOwn(Long userId, Long productId) {
        requireActiveProduct(productId);
        Review review = findOwnVisibleReview(userId, productId);
        return loadVisible(review.getId());
    }

    // ---- helpers ------------------------------------------------------------------------------

    private void requireActiveProduct(Long productId) {
        reviewQueryRepository
            .findProductStatus(productId)
            .filter(ACTIVE_STATUS::equals)
            .orElseThrow(ReviewService::productNotFound);
    }

    /** Locks the product row (see ReviewRepository) and returns its status. */
    private String lockProduct(Long productId) {
        return reviewRepository
            .lockProductStatus(productId)
            .orElseThrow(ReviewService::productNotFound);
    }

    private Review findOwnVisibleReview(Long userId, Long productId) {
        return reviewRepository
            .findByUserIdAndProductId(userId, productId)
            .filter(review -> !review.isDeleted())
            .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
    }

    private ReviewResponse loadVisible(Long reviewId) {
        return reviewQueryRepository
            .findVisibleById(reviewId)
            .orElseThrow(() -> new IllegalStateException("Review " + reviewId + " not found after save"));
    }

    private static ResourceNotFoundException productNotFound() {
        return new ResourceNotFoundException("Product not found");
    }

    private static int clampPage(int page) {
        return Math.max(page, 0);
    }

    private static int clampSize(int size) {
        return Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
    }
}
