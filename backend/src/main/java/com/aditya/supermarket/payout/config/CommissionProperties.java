package com.aditya.supermarket.payout.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Platform commission settings.
 *
 * @param ratePercent percentage of a sub-order's items subtotal the platform keeps (0-100)
 */
@Validated
@ConfigurationProperties(prefix = "app.commission")
public record CommissionProperties(
    @DefaultValue("10") @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal ratePercent) {
}
