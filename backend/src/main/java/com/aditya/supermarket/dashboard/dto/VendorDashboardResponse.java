package com.aditya.supermarket.dashboard.dto;

import com.aditya.supermarket.order.entity.SubOrderStatus;
import com.aditya.supermarket.payout.dto.EarningsSummaryResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @param totalSales    items value of delivered sub-orders (before commission)
 * @param ordersByStatus sub-orders per status the vendor can see; every status is present, zero when none
 */
public record VendorDashboardResponse(
    BigDecimal totalSales,
    Map<SubOrderStatus, Long> ordersByStatus,
    EarningsSummaryResponse earnings,
    List<RecentSubOrderResponse> recentOrders,
    List<TopProductResponse> topProducts) {
}
