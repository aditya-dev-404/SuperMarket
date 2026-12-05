package com.aditya.supermarket.review.dto;

import java.time.Instant;

/** A review as seen by an admin, including removed ones and who wrote them. */
public record AdminReviewResponse(
    Long id,
    Long productId,
    String productName,
    String reviewerName,
    String reviewerEmail,
    int rating,
    String title,
    String comment,
    boolean edited,
    Instant createdAt,
    boolean removed,
    Instant removedAt,
    String removalReason) {}
