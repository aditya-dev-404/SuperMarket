package com.aditya.supermarket.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body for creating or editing a review. Blank title/comment are stored as null. */
public record ReviewRequest(
    @NotNull(message = "Rating is required") @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    Integer rating,
    @Size(max = 100, message = "Title must be at most 100 characters") String title,
    @Size(max = 2000, message = "Comment must be at most 2000 characters") String comment) {

    public ReviewRequest {
        title = blankToNull(title);
        comment = blankToNull(comment);
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
