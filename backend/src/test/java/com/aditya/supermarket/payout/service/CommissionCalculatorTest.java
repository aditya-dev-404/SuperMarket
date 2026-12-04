package com.aditya.supermarket.payout.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CommissionCalculatorTest {

    @Test
    void split_takesFlatPercentage() {
        CommissionCalculator.Split split = CommissionCalculator.split(new BigDecimal("1000.00"), new BigDecimal("10"));

        assertThat(split.commission()).isEqualByComparingTo("100.00");
        assertThat(split.net()).isEqualByComparingTo("900.00");
    }

    @Test
    void split_roundsCommissionHalfUp() {
        // 10% of 1999.99 is 199.999, which rounds to 200.00
        CommissionCalculator.Split split = CommissionCalculator.split(new BigDecimal("1999.99"), new BigDecimal("10"));

        assertThat(split.commission()).isEqualByComparingTo("200.00");
        assertThat(split.net()).isEqualByComparingTo("1799.99");
    }

    @Test
    void split_supportsFractionalRates() {
        CommissionCalculator.Split split = CommissionCalculator.split(new BigDecimal("333.33"), new BigDecimal("12.5"));

        assertThat(split.commission()).isEqualByComparingTo("41.67");
        assertThat(split.net()).isEqualByComparingTo("291.66");
    }

    @Test
    void split_zeroRate_keepsEverythingForVendor() {
        CommissionCalculator.Split split = CommissionCalculator.split(new BigDecimal("250.00"), BigDecimal.ZERO);

        assertThat(split.commission()).isEqualByComparingTo("0.00");
        assertThat(split.net()).isEqualByComparingTo("250.00");
    }

    @Test
    void split_partsAlwaysAddUpToGross() {
        BigDecimal gross = new BigDecimal("777.77");

        CommissionCalculator.Split split = CommissionCalculator.split(gross, new BigDecimal("7.33"));

        assertThat(split.commission().add(split.net())).isEqualByComparingTo(gross);
    }
}
