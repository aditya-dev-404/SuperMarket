package com.aditya.supermarket.payout.entity;

public enum PayoutStatus {
    /** Admin has set the payout aside but has not transferred the money yet. */
    CREATED,
    /** Money transferred; a payment reference has been recorded. */
    PAID
}
