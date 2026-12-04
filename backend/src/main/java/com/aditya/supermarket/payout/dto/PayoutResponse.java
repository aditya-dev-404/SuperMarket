package com.aditya.supermarket.payout.dto;

import com.aditya.supermarket.payout.entity.Payout;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import com.aditya.supermarket.vendor.entity.Vendor;
import java.math.BigDecimal;
import java.time.Instant;

public record PayoutResponse(
    Long id,
    Long vendorId,
    String storeName,
    BigDecimal amount,
    PayoutStatus status,
    String reference,
    Instant createdAt,
    Instant paidAt) {

    public static PayoutResponse from(Payout payout) {
        Vendor vendor = payout.getVendor();
        return new PayoutResponse(payout.getId(), vendor.getId(), vendor.getStoreName(), payout.getAmount(),
            payout.getStatus(), payout.getReference(), payout.getCreatedAt(), payout.getPaidAt());
    }
}
