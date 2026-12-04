package com.aditya.supermarket.dashboard.dto;

import com.aditya.supermarket.order.entity.SubOrderStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record RecentSubOrderResponse(
    Long subOrderId,
    String orderNumber,
    Instant orderedAt,
    SubOrderStatus status,
    BigDecimal subtotal) {
}
