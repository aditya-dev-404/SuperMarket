package com.aditya.supermarket.payout.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Splits an amount into the platform's commission and the vendor's net share.
 * Pure arithmetic, kept apart from persistence so the rounding rule is easy to test.
 */
public final class CommissionCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private CommissionCalculator() {
    }

    /**
     * The commission is rounded half-up to paise; the vendor gets the remainder, so the two
     * parts always add up to the gross amount exactly.
     */
    public static Split split(BigDecimal grossAmount, BigDecimal ratePercent) {
        BigDecimal gross = grossAmount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal commission = gross.multiply(ratePercent).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        return new Split(commission, gross.subtract(commission));
    }

    public record Split(BigDecimal commission, BigDecimal net) {
    }
}
