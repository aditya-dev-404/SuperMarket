package com.aditya.supermarket.payout.dto;

import com.aditya.supermarket.order.entity.SubOrder;
import com.aditya.supermarket.payout.entity.EarningStatus;
import com.aditya.supermarket.payout.entity.VendorEarning;
import java.math.BigDecimal;
import java.time.Instant;

public record VendorEarningResponse(
    Long id,
    Long subOrderId,
    String orderNumber,
    Instant deliveredAt,
    BigDecimal grossAmount,
    BigDecimal commissionRate,
    BigDecimal commissionAmount,
    BigDecimal netAmount,
    EarningStatus status,
    Long payoutId) {

    public static VendorEarningResponse from(VendorEarning earning) {
        SubOrder subOrder = earning.getSubOrder();
        Long payoutId = earning.getPayout() == null ? null : earning.getPayout().getId();
        return new VendorEarningResponse(earning.getId(), subOrder.getId(),
            subOrder.getCustomerOrder().getOrderNumber(), subOrder.getDeliveredAt(),
            earning.getGrossAmount(), earning.getCommissionRate(), earning.getCommissionAmount(),
            earning.getNetAmount(), earning.getStatus(), payoutId);
    }
}
