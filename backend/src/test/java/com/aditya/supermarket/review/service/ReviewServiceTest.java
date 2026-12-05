package com.aditya.supermarket.review.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.common.exception.DuplicateResourceException;
import com.aditya.supermarket.common.exception.ResourceNotFoundException;
import com.aditya.supermarket.review.dto.EligibilityStatus;
import com.aditya.supermarket.review.dto.ReviewEligibilityResponse;
import com.aditya.supermarket.review.dto.ReviewRequest;
import com.aditya.supermarket.review.dto.ReviewResponse;
import com.aditya.supermarket.review.dto.ReviewSummaryResponse;
import com.aditya.supermarket.review.entity.Review;
import com.aditya.supermarket.review.repository.ReviewQueryRepository;
import com.aditya.supermarket.review.repository.ReviewRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    private static final long USER_ID = 20L;
    private static final long PRODUCT_ID = 10L;
    private static final Instant NOW = Instant.parse("2026-12-05T10:00:00Z");

    @Mock private ReviewRepository reviewRepository;
    @Mock private ReviewQueryRepository reviewQueryRepository;

    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewService =
            new ReviewService(
                reviewRepository, reviewQueryRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static ReviewRequest request(int rating) {
        return new ReviewRequest(rating, "Great", "Loved it");
    }

    private static Review existingReview(long id) {
        Review review = Review.create(PRODUCT_ID, USER_ID, 4, "Good", "Works well");
        ReflectionTestUtils.setField(review, "id", id);
        return review;
    }

    private static ReviewResponse responseFor(long id, int rating) {
        return new ReviewResponse(
            id, PRODUCT_ID, rating, "Great", "Loved it", "Aditya K.", true, false, NOW, NOW);
    }

    // ---- create -------------------------------------------------------------------------------

    @Test
    void create_savesReviewAndRecalculatesRating() {
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.empty());
        when(reviewQueryRepository.hasDeliveredPurchase(USER_ID, PRODUCT_ID)).thenReturn(true);
        when(reviewRepository.saveAndFlush(any(Review.class)))
            .thenAnswer(
                invocation -> {
                    Review review = invocation.getArgument(0);
                    ReflectionTestUtils.setField(review, "id", 7L);
                    return review;
                });
        when(reviewQueryRepository.findVisibleById(7L)).thenReturn(Optional.of(responseFor(7L, 5)));

        ReviewResponse result = reviewService.create(USER_ID, PRODUCT_ID, request(5));

        assertThat(result.id()).isEqualTo(7L);
        verify(reviewRepository).recalculateProductRating(PRODUCT_ID);
    }

    @Test
    void create_rejects_whenProductNotFound() {
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.create(USER_ID, PRODUCT_ID, request(5)))
            .isInstanceOf(ResourceNotFoundException.class);
        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void create_rejects_whenProductNotActive() {
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ARCHIVED"));

        assertThatThrownBy(() -> reviewService.create(USER_ID, PRODUCT_ID, request(5)))
            .isInstanceOf(ResourceNotFoundException.class);
        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void create_rejects_whenNotPurchased() {
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.empty());
        when(reviewQueryRepository.hasDeliveredPurchase(USER_ID, PRODUCT_ID)).thenReturn(false);

        assertThatThrownBy(() -> reviewService.create(USER_ID, PRODUCT_ID, request(5)))
            .isInstanceOf(BusinessRuleException.class);
        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void create_rejects_whenAlreadyReviewed() {
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.of(existingReview(3L)));

        assertThatThrownBy(() -> reviewService.create(USER_ID, PRODUCT_ID, request(5)))
            .isInstanceOf(DuplicateResourceException.class);
        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void create_rejects_whenReviewWasRemovedByAdmin() {
        Review removed = existingReview(3L);
        removed.softDelete(99L, "Spam", NOW);
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.of(removed));

        assertThatThrownBy(() -> reviewService.create(USER_ID, PRODUCT_ID, request(5)))
            .isInstanceOf(BusinessRuleException.class);
        verify(reviewRepository, never()).saveAndFlush(any());
    }

    // ---- update -------------------------------------------------------------------------------

    @Test
    void update_editsReviewAndRecalculatesRating() {
        Review review = existingReview(3L);
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.of(review));
        when(reviewQueryRepository.findVisibleById(3L)).thenReturn(Optional.of(responseFor(3L, 5)));

        reviewService.update(USER_ID, PRODUCT_ID, request(5));

        assertThat(review.getRating()).isEqualTo(5);
        assertThat(review.getEditedAt()).isEqualTo(NOW);
        verify(reviewRepository).recalculateProductRating(PRODUCT_ID);
    }

    @Test
    void update_rejects_whenReviewMissing() {
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.update(USER_ID, PRODUCT_ID, request(5)))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_rejects_whenReviewRemovedByAdmin() {
        Review removed = existingReview(3L);
        removed.softDelete(99L, "Spam", NOW);
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.of(removed));

        assertThatThrownBy(() -> reviewService.update(USER_ID, PRODUCT_ID, request(5)))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---- delete own ---------------------------------------------------------------------------

    @Test
    void deleteOwn_removesReviewAndRecalculatesRating() {
        Review review = existingReview(3L);
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.of(review));

        reviewService.deleteOwn(USER_ID, PRODUCT_ID);

        verify(reviewRepository).delete(review);
        verify(reviewRepository).recalculateProductRating(PRODUCT_ID);
    }

    @Test
    void deleteOwn_rejects_whenReviewRemovedByAdmin() {
        Review removed = existingReview(3L);
        removed.softDelete(99L, "Spam", NOW);
        when(reviewRepository.lockProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.of(removed));

        assertThatThrownBy(() -> reviewService.deleteOwn(USER_ID, PRODUCT_ID))
            .isInstanceOf(ResourceNotFoundException.class);
        verify(reviewRepository, never()).delete(any(Review.class));
    }

    // ---- eligibility --------------------------------------------------------------------------

    @Test
    void eligibility_canReview_whenPurchasedAndNotYetReviewed() {
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.empty());
        when(reviewQueryRepository.hasDeliveredPurchase(USER_ID, PRODUCT_ID)).thenReturn(true);

        ReviewEligibilityResponse result = reviewService.eligibility(USER_ID, PRODUCT_ID);

        assertThat(result.canReview()).isTrue();
        assertThat(result.status()).isEqualTo(EligibilityStatus.CAN_REVIEW);
    }

    @Test
    void eligibility_notPurchased_whenNoDeliveredOrder() {
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.empty());
        when(reviewQueryRepository.hasDeliveredPurchase(USER_ID, PRODUCT_ID)).thenReturn(false);

        ReviewEligibilityResponse result = reviewService.eligibility(USER_ID, PRODUCT_ID);

        assertThat(result.canReview()).isFalse();
        assertThat(result.status()).isEqualTo(EligibilityStatus.NOT_PURCHASED);
    }

    @Test
    void eligibility_alreadyReviewed_returnsReviewId() {
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.of(existingReview(3L)));

        ReviewEligibilityResponse result = reviewService.eligibility(USER_ID, PRODUCT_ID);

        assertThat(result.status()).isEqualTo(EligibilityStatus.ALREADY_REVIEWED);
        assertThat(result.reviewId()).isEqualTo(3L);
    }

    @Test
    void eligibility_reviewRemoved_whenAdminDeletedIt() {
        Review removed = existingReview(3L);
        removed.softDelete(99L, "Spam", NOW);
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.of(removed));

        ReviewEligibilityResponse result = reviewService.eligibility(USER_ID, PRODUCT_ID);

        assertThat(result.canReview()).isFalse();
        assertThat(result.status()).isEqualTo(EligibilityStatus.REVIEW_REMOVED);
    }

    // ---- own review ---------------------------------------------------------------------------

    @Test
    void findOwn_returnsTheCustomersVisibleReview() {
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.of(existingReview(3L)));
        when(reviewQueryRepository.findVisibleById(3L)).thenReturn(Optional.of(responseFor(3L, 4)));

        ReviewResponse result = reviewService.findOwn(USER_ID, PRODUCT_ID);

        assertThat(result.id()).isEqualTo(3L);
    }

    @Test
    void findOwn_rejects_whenCustomerHasNoVisibleReview() {
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewRepository.findByUserIdAndProductId(USER_ID, PRODUCT_ID))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.findOwn(USER_ID, PRODUCT_ID))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---- public reads -------------------------------------------------------------------------

    @Test
    void summary_computesAverageAndKeepsBreakdown() {
        Map<Integer, Long> counts = new LinkedHashMap<>();
        counts.put(5, 2L);
        counts.put(4, 1L);
        counts.put(3, 0L);
        counts.put(2, 0L);
        counts.put(1, 0L);
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewQueryRepository.countByRating(PRODUCT_ID)).thenReturn(counts);

        ReviewSummaryResponse result = reviewService.summary(PRODUCT_ID);

        assertThat(result.reviewCount()).isEqualTo(3L);
        assertThat(result.averageRating()).isEqualByComparingTo(new BigDecimal("4.67"));
        assertThat(result.breakdown()).containsEntry(5, 2L).containsEntry(1, 0L);
    }

    @Test
    void summary_isZero_whenProductHasNoReviews() {
        Map<Integer, Long> counts = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            counts.put(star, 0L);
        }
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewQueryRepository.countByRating(PRODUCT_ID)).thenReturn(counts);

        ReviewSummaryResponse result = reviewService.summary(PRODUCT_ID);

        assertThat(result.reviewCount()).isZero();
        assertThat(result.averageRating()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void listProductReviews_clampsPageSize() {
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ACTIVE"));
        when(reviewQueryRepository.findVisibleByProduct(eq(PRODUCT_ID), anyInt(), anyLong()))
            .thenReturn(List.of());
        when(reviewQueryRepository.countVisibleByProduct(PRODUCT_ID)).thenReturn(0L);

        reviewService.listProductReviews(PRODUCT_ID, -1, 500);

        verify(reviewQueryRepository).findVisibleByProduct(PRODUCT_ID, 50, 0L);
    }

    @Test
    void listProductReviews_rejects_whenProductNotActive() {
        when(reviewQueryRepository.findProductStatus(PRODUCT_ID)).thenReturn(Optional.of("ARCHIVED"));

        assertThatThrownBy(() -> reviewService.listProductReviews(PRODUCT_ID, 0, 10))
            .isInstanceOf(ResourceNotFoundException.class);
    }
}
