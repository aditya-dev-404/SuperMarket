package com.aditya.supermarket.review.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.common.exception.ResourceNotFoundException;
import com.aditya.supermarket.review.dto.ReviewVisibility;
import com.aditya.supermarket.review.entity.Review;
import com.aditya.supermarket.review.repository.ReviewModerationQueryRepository;
import com.aditya.supermarket.review.repository.ReviewRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AdminReviewServiceTest {

    private static final long ADMIN_ID = 99L;
    private static final long REVIEW_ID = 3L;
    private static final long PRODUCT_ID = 10L;
    private static final Instant NOW = Instant.parse("2026-12-05T10:00:00Z");

    @Mock private ReviewRepository reviewRepository;
    @Mock private ReviewModerationQueryRepository moderationQueryRepository;

    private AdminReviewService adminReviewService;

    @BeforeEach
    void setUp() {
        adminReviewService =
            new AdminReviewService(
                reviewRepository, moderationQueryRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static Review review() {
        Review review = Review.create(PRODUCT_ID, 20L, 4, "Good", "Works well");
        ReflectionTestUtils.setField(review, "id", REVIEW_ID);
        return review;
    }

    @Test
    void remove_softDeletesAndRecalculatesRating() {
        Review review = review();
        when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.of(review));

        adminReviewService.remove(ADMIN_ID, REVIEW_ID, "  Abusive language  ");

        assertThat(review.isDeleted()).isTrue();
        assertThat(review.getDeletedBy()).isEqualTo(ADMIN_ID);
        assertThat(review.getDeletionReason()).isEqualTo("Abusive language");
        assertThat(review.getDeletedAt()).isEqualTo(NOW);
        verify(reviewRepository).lockProductStatus(PRODUCT_ID);
        verify(reviewRepository).recalculateProductRating(PRODUCT_ID);
    }

    @Test
    void remove_rejects_whenReviewMissing() {
        when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminReviewService.remove(ADMIN_ID, REVIEW_ID, "Spam"))
            .isInstanceOf(ResourceNotFoundException.class);
        verify(reviewRepository, never()).recalculateProductRating(anyLong());
    }

    @Test
    void remove_rejects_whenAlreadyRemoved() {
        Review review = review();
        review.softDelete(ADMIN_ID, "Spam", NOW);
        when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.of(review));

        assertThatThrownBy(() -> adminReviewService.remove(ADMIN_ID, REVIEW_ID, "Again"))
            .isInstanceOf(BusinessRuleException.class);
        verify(reviewRepository, never()).recalculateProductRating(anyLong());
    }

    @Test
    void list_clampsPageSize() {
        when(moderationQueryRepository.findForAdmin(null, ReviewVisibility.ALL, 50, 0L))
            .thenReturn(List.of());
        when(moderationQueryRepository.countForAdmin(null, ReviewVisibility.ALL)).thenReturn(0L);

        adminReviewService.list(null, ReviewVisibility.ALL, -2, 500);

        verify(moderationQueryRepository).findForAdmin(null, ReviewVisibility.ALL, 50, 0L);
    }
}
