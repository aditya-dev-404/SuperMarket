package com.aditya.supermarket.payout.repository;

import java.math.BigDecimal;

/**
 * Query projection: lifetime earning totals of one vendor. Every value is null when the
 * vendor has no earnings, so the service turns nulls into zero.
 */
public interface EarningsTotals {

    BigDecimal getTotalGross();

    BigDecimal getTotalCommission();

    BigDecimal getTotalNet();

    BigDecimal getAvailableBalance();

    BigDecimal getInPayoutAmount();

    BigDecimal getPaidOutAmount();
}
