package com.aditya.supermarket.payout.dto;

import com.aditya.supermarket.payout.repository.VendorBalance;
import java.math.BigDecimal;

public record VendorBalanceResponse(Long vendorId, String storeName, BigDecimal availableAmount, long earningsCount) {

    public static VendorBalanceResponse from(VendorBalance balance) {
        return new VendorBalanceResponse(balance.getVendorId(), balance.getStoreName(),
            balance.getAvailableAmount(), balance.getEarningsCount());
    }
}
