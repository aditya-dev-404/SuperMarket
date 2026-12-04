package com.aditya.supermarket.payout.repository;

import java.math.BigDecimal;

/**
 * Query projection: a vendor and the total of their earnings that are still waiting for a payout.
 */
public interface VendorBalance {

    Long getVendorId();

    String getStoreName();

    BigDecimal getAvailableAmount();

    Long getEarningsCount();
}
