package com.aditya.supermarket.dashboard.dto;

import java.math.BigDecimal;

/**
 * @param availableToPayOut earned by vendors but not yet in any payout
 * @param inPayoutAmount    in payouts that are created but not yet marked as paid
 * @param paidOutAmount     already transferred to vendors
 * @param pendingPayouts    number of payouts waiting to be marked as paid
 */
public record PayoutOverviewResponse(
    BigDecimal availableToPayOut,
    BigDecimal inPayoutAmount,
    BigDecimal paidOutAmount,
    long pendingPayouts) {
}
