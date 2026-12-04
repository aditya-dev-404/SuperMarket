package com.aditya.supermarket.dashboard.dto;

import com.aditya.supermarket.order.entity.SubOrderStatus;
import java.math.BigDecimal;
import java.util.Map;

/**
 * @param totalSales        items value of all delivered sub-orders on the platform
 * @param commissionEarned  platform commission on those sales, as recorded at delivery time
 * @param ordersByStatus    sub-orders per status; every status is present, zero when none
 * @param pendingVendorApplications vendor applications waiting for admin review
 */
public record AdminDashboardResponse(
    BigDecimal totalSales,
    BigDecimal commissionEarned,
    Map<SubOrderStatus, Long> ordersByStatus,
    long customerCount,
    long approvedVendorCount,
    long pendingVendorApplications,
    PayoutOverviewResponse payouts) {
}
