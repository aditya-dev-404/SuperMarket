package com.aditya.supermarket.review.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class ReviewTest {

    private static final Instant NOW = Instant.parse("2026-12-05T10:00:00Z");

    private Review newReview() {
        return Review.create(10L, 20L, 4, "Good", "Works well");
    }

    @Test
    void edit_marksReviewEdited_whenContentChanges() {
        Review review = newReview();

        review.edit(5, "Great", "Works really well", NOW);

        assertThat(review.getRating()).isEqualTo(5);
        assertThat(review.getTitle()).isEqualTo("Great");
        assertThat(review.getComment()).isEqualTo("Works really well");
        assertThat(review.isEdited()).isTrue();
        assertThat(review.getEditedAt()).isEqualTo(NOW);
    }

    @Test
    void edit_doesNotMarkEdited_whenNothingChanged() {
        Review review = newReview();

        review.edit(4, "Good", "Works well", NOW);

        assertThat(review.isEdited()).isFalse();
        assertThat(review.getEditedAt()).isNull();
    }

    @Test
    void softDelete_recordsWhoWhenAndWhy() {
        Review review = newReview();

        review.softDelete(99L, "Abusive language", NOW);

        assertThat(review.isDeleted()).isTrue();
        assertThat(review.getDeletedBy()).isEqualTo(99L);
        assertThat(review.getDeletionReason()).isEqualTo("Abusive language");
        assertThat(review.getDeletedAt()).isEqualTo(NOW);
    }
}
