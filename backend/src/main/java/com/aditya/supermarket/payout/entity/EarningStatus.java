package com.aditya.supermarket.payout.entity;

/**
 * Where a vendor earning stands in the payout cycle.
 */
public enum EarningStatus {
    /** Delivered and not yet part of any payout; counts towards the vendor's payable balance. */
    AVAILABLE,
    /** Already included in a payout (created or paid). */
    IN_PAYOUT
}
