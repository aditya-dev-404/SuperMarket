package com.aditya.supermarket.review.dto;

public enum EligibilityStatus {
    /** Delivered purchase and no review yet. */
    CAN_REVIEW,
    /** The customer already has a visible review (edit or delete it instead). */
    ALREADY_REVIEWED,
    /** No delivered order contains this product. */
    NOT_PURCHASED,
    /** An admin removed the customer's review; a new one is not allowed. */
    REVIEW_REMOVED
}
