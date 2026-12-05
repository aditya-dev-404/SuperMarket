package com.aditya.supermarket.review.dto;

/** Tells the frontend whether to show the review form, the existing review, or nothing. */
public record ReviewEligibilityResponse(
    boolean canReview, EligibilityStatus status, Long reviewId) {

    public static ReviewEligibilityResponse eligible() {
        return new ReviewEligibilityResponse(true, EligibilityStatus.CAN_REVIEW, null);
    }

    public static ReviewEligibilityResponse alreadyReviewed(Long reviewId) {
        return new ReviewEligibilityResponse(false, EligibilityStatus.ALREADY_REVIEWED, reviewId);
    }

    public static ReviewEligibilityResponse notPurchased() {
        return new ReviewEligibilityResponse(false, EligibilityStatus.NOT_PURCHASED, null);
    }

    public static ReviewEligibilityResponse removed() {
        return new ReviewEligibilityResponse(false, EligibilityStatus.REVIEW_REMOVED, null);
    }
}
