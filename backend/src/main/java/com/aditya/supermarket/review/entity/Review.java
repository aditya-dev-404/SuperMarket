package com.aditya.supermarket.review.entity;

import com.aditya.supermarket.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A customer's review of a product. Product and author are held as plain ids so the review stays
 * decoupled from the catalog and user entities; reads that need names go through
 * {@code ReviewQueryRepository}.
 */
@Entity
@Table(name = "reviews")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review extends BaseEntity {

    @Column(name = "product_id", nullable = false, updatable = false)
    private Long productId;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(nullable = false)
    private int rating;

    @Column(length = 100)
    private String title;

    @Column(name = "body", length = 2000)
    private String comment;

    @Column(name = "edited_at")
    private Instant editedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "deleted_by")
    private Long deletedBy;

    @Column(name = "deletion_reason", length = 255)
    private String deletionReason;

    public static Review create(
        Long productId, Long userId, int rating, String title, String comment) {
        Review review = new Review();
        review.productId = productId;
        review.userId = userId;
        review.rating = rating;
        review.title = title;
        review.comment = comment;
        return review;
    }

    /** Applies new content; the "edited" mark is only set when something actually changed. */
    public void edit(int newRating, String newTitle, String newComment, Instant now) {
        boolean changed =
            rating != newRating
                || !Objects.equals(title, newTitle)
                || !Objects.equals(comment, newComment);
        if (!changed) {
            return;
        }
        this.rating = newRating;
        this.title = newTitle;
        this.comment = newComment;
        this.editedAt = now;
    }

    /** Admin moderation: the row stays (and keeps blocking a new review) but is no longer visible. */
    public void softDelete(Long adminId, String reason, Instant now) {
        this.deletedAt = now;
        this.deletedBy = adminId;
        this.deletionReason = reason;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public boolean isEdited() {
        return editedAt != null;
    }
}
