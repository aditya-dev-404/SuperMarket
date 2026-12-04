package com.aditya.supermarket.dashboard.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.aditya.supermarket.dashboard.dto.AdminDashboardResponse;
import com.aditya.supermarket.dashboard.repository.DashboardQueryRepository;
import com.aditya.supermarket.dashboard.repository.DashboardQueryRepository.PayoutTotal;
import com.aditya.supermarket.dashboard.repository.DashboardUserCounts;
import com.aditya.supermarket.dashboard.repository.DashboardVendorCounts;
import com.aditya.supermarket.order.entity.SubOrderStatus;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import com.aditya.supermarket.user.entity.Role;
import com.aditya.supermarket.vendor.entity.VendorStatus;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceTest {

    @Mock
    private DashboardQueryRepository queries;
    @Mock
    private DashboardUserCounts userCounts;
    @Mock
    private DashboardVendorCounts vendorCounts;

    private AdminDashboardService service;

    @BeforeEach
    void setUp() {
        service = new AdminDashboardService(queries, userCounts, vendorCounts);
    }

    @Test
    void dashboard_combinesPlatformFigures() {
        when(queries.deliveredSalesOfPlatform()).thenReturn(new BigDecimal("10000.00"));
        when(queries.totalCommission()).thenReturn(new BigDecimal("1000.00"));
        when(queries.countSubOrdersByStatus(null)).thenReturn(Map.of("SHIPPED", 3L, "CANCELLED", 1L));
        when(userCounts.countByRole(Role.CUSTOMER)).thenReturn(40L);
        when(vendorCounts.countByStatus(VendorStatus.APPROVED)).thenReturn(6L);
        when(vendorCounts.countByStatus(VendorStatus.PENDING)).thenReturn(2L);
        when(queries.availableToPayOut()).thenReturn(new BigDecimal("4500.00"));
        when(queries.payoutTotalsByStatus()).thenReturn(Map.of(
            PayoutStatus.CREATED, new PayoutTotal(new BigDecimal("900.00"), 2L),
            PayoutStatus.PAID, new PayoutTotal(new BigDecimal("3600.00"), 4L)));

        AdminDashboardResponse response = service.dashboard();

        assertThat(response.totalSales()).isEqualByComparingTo("10000.00");
        assertThat(response.commissionEarned()).isEqualByComparingTo("1000.00");
        assertThat(response.ordersByStatus())
            .containsEntry(SubOrderStatus.SHIPPED, 3L)
            .containsEntry(SubOrderStatus.CANCELLED, 1L)
            .containsEntry(SubOrderStatus.PLACED, 0L);
        assertThat(response.customerCount()).isEqualTo(40L);
        assertThat(response.approvedVendorCount()).isEqualTo(6L);
        assertThat(response.pendingVendorApplications()).isEqualTo(2L);
        assertThat(response.payouts().availableToPayOut()).isEqualByComparingTo("4500.00");
        assertThat(response.payouts().inPayoutAmount()).isEqualByComparingTo("900.00");
        assertThat(response.payouts().paidOutAmount()).isEqualByComparingTo("3600.00");
        assertThat(response.payouts().pendingPayouts()).isEqualTo(2L);
    }

    @Test
    void dashboard_showsZeroPayouts_whenNoneExist() {
        when(queries.deliveredSalesOfPlatform()).thenReturn(BigDecimal.ZERO);
        when(queries.totalCommission()).thenReturn(BigDecimal.ZERO);
        when(queries.countSubOrdersByStatus(null)).thenReturn(Map.of());
        when(queries.availableToPayOut()).thenReturn(BigDecimal.ZERO);
        when(queries.payoutTotalsByStatus()).thenReturn(Map.of());

        AdminDashboardResponse response = service.dashboard();

        assertThat(response.payouts().inPayoutAmount()).isEqualByComparingTo("0");
        assertThat(response.payouts().paidOutAmount()).isEqualByComparingTo("0");
        assertThat(response.payouts().pendingPayouts()).isZero();
    }
}
