package com.aditya.supermarket.review.dto;

import java.time.Instant;

/** A visible review as shown on the product page. Every review is a verified purchase. */
public record ReviewResponse(
    Long id,
    Long productId,
    int rating,
    String title,
    String comment,
    String reviewerName,
    boolean verifiedPurchase,
    boolean edited,
    Instant createdAt,
    Instant updatedAt) {}
