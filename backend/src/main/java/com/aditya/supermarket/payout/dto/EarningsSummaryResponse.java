package com.aditya.supermarket.payout.dto;

import java.math.BigDecimal;

/**
 * Lifetime figures for one vendor.
 *
 * @param availableBalance earned but not yet in any payout
 * @param inPayoutAmount   in a payout the admin has created but not yet marked as paid
 * @param paidOutAmount    already transferred to the vendor
 */
public record EarningsSummaryResponse(
    BigDecimal totalGross,
    BigDecimal totalCommission,
    BigDecimal totalNet,
    BigDecimal availableBalance,
    BigDecimal inPayoutAmount,
    BigDecimal paidOutAmount) {
}
