package com.aditya.supermarket.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Admin removal of a review; the reason is required and kept in the audit trail. */
public record RemoveReviewRequest(
    @NotBlank(message = "Reason is required")
    @Size(max = 255, message = "Reason must be at most 255 characters")
    String reason) {}
