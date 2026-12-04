package com.aditya.supermarket.dashboard.service;

import com.aditya.supermarket.dashboard.dto.AdminDashboardResponse;
import com.aditya.supermarket.dashboard.dto.PayoutOverviewResponse;
import com.aditya.supermarket.dashboard.repository.DashboardQueryRepository;
import com.aditya.supermarket.dashboard.repository.DashboardQueryRepository.PayoutTotal;
import com.aditya.supermarket.dashboard.repository.DashboardUserCounts;
import com.aditya.supermarket.dashboard.repository.DashboardVendorCounts;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import com.aditya.supermarket.user.entity.Role;
import com.aditya.supermarket.vendor.entity.VendorStatus;
import java.math.BigDecimal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private static final PayoutTotal NO_PAYOUTS = new PayoutTotal(BigDecimal.ZERO, 0L);

    private final DashboardQueryRepository queries;
    private final DashboardUserCounts userCounts;
    private final DashboardVendorCounts vendorCounts;

    @Transactional(readOnly = true)
    public AdminDashboardResponse dashboard() {
        return new AdminDashboardResponse(
            queries.deliveredSalesOfPlatform(),
            queries.totalCommission(),
            StatusCounts.zeroFilled(queries.countSubOrdersByStatus(null)),
            userCounts.countByRole(Role.CUSTOMER),
            vendorCounts.countByStatus(VendorStatus.APPROVED),
            vendorCounts.countByStatus(VendorStatus.PENDING),
            payoutOverview());
    }

    private PayoutOverviewResponse payoutOverview() {
        Map<PayoutStatus, PayoutTotal> totals = queries.payoutTotalsByStatus();
        PayoutTotal created = totals.getOrDefault(PayoutStatus.CREATED, NO_PAYOUTS);
        PayoutTotal paid = totals.getOrDefault(PayoutStatus.PAID, NO_PAYOUTS);
        return new PayoutOverviewResponse(queries.availableToPayOut(), created.amount(), paid.amount(),
            created.count());
    }
}
