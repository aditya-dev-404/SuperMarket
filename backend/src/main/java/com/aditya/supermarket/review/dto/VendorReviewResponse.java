package com.aditya.supermarket.review.dto;

import java.time.Instant;

/** A visible review of one of the vendor's products (read-only). */
public record VendorReviewResponse(
    Long id,
    Long productId,
    String productName,
    String reviewerName,
    int rating,
    String title,
    String comment,
    boolean edited,
    Instant createdAt) {}
