package com.aditya.supermarket.review.dto;

import java.time.Instant;

/** A customer's own review together with the product it belongs to ("My reviews" page). */
public record MyReviewResponse(
    Long id,
    Long productId,
    String productName,
    String productSlug,
    int rating,
    String title,
    String comment,
    boolean edited,
    Instant createdAt,
    Instant updatedAt) {}
