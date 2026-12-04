package com.aditya.supermarket.dashboard.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.aditya.supermarket.dashboard.dto.RecentSubOrderResponse;
import com.aditya.supermarket.dashboard.dto.TopProductResponse;
import com.aditya.supermarket.dashboard.dto.VendorDashboardResponse;
import com.aditya.supermarket.dashboard.repository.DashboardQueryRepository;
import com.aditya.supermarket.order.entity.SubOrderStatus;
import com.aditya.supermarket.payout.dto.EarningsSummaryResponse;
import com.aditya.supermarket.payout.service.VendorEarningService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VendorDashboardServiceTest {

    private static final Long VENDOR_ID = 7L;

    @Mock
    private DashboardQueryRepository queries;
    @Mock
    private VendorEarningService vendorEarningService;

    private VendorDashboardService service;

    @BeforeEach
    void setUp() {
        service = new VendorDashboardService(queries, vendorEarningService);
    }

    @Test
    void dashboard_combinesSalesCountsEarningsRecentOrdersAndTopProducts() {
        EarningsSummaryResponse earnings = new EarningsSummaryResponse(new BigDecimal("2000.00"),
            new BigDecimal("200.00"), new BigDecimal("1800.00"), new BigDecimal("900.00"),
            new BigDecimal("450.00"), new BigDecimal("450.00"));
        RecentSubOrderResponse recent = new RecentSubOrderResponse(11L, "SM-20261110-ABC123",
            Instant.parse("2026-11-10T10:00:00Z"), SubOrderStatus.PLACED, new BigDecimal("500.00"));
        TopProductResponse top = new TopProductResponse(3L, "Blue T-Shirt", 12, new BigDecimal("6000.00"));
        when(queries.deliveredSalesOfVendor(VENDOR_ID)).thenReturn(new BigDecimal("2000.00"));
        when(queries.countSubOrdersByStatus(VENDOR_ID))
            .thenReturn(Map.of("PLACED", 2L, "DELIVERED", 5L));
        when(vendorEarningService.summary(VENDOR_ID)).thenReturn(earnings);
        when(queries.recentSubOrders(VENDOR_ID, VendorDashboardService.RECENT_ORDERS_LIMIT))
            .thenReturn(List.of(recent));
        when(queries.topProducts(VENDOR_ID, VendorDashboardService.TOP_PRODUCTS_LIMIT))
            .thenReturn(List.of(top));

        VendorDashboardResponse response = service.dashboard(VENDOR_ID);

        assertThat(response.totalSales()).isEqualByComparingTo("2000.00");
        assertThat(response.ordersByStatus())
            .containsEntry(SubOrderStatus.PLACED, 2L)
            .containsEntry(SubOrderStatus.DELIVERED, 5L);
        assertThat(response.earnings()).isSameAs(earnings);
        assertThat(response.recentOrders()).containsExactly(recent);
        assertThat(response.topProducts()).containsExactly(top);
    }

    @Test
    void dashboard_fillsMissingStatusesWithZero_andHidesPendingPayment() {
        when(queries.deliveredSalesOfVendor(VENDOR_ID)).thenReturn(BigDecimal.ZERO);
        when(queries.countSubOrdersByStatus(VENDOR_ID)).thenReturn(Map.of());
        when(vendorEarningService.summary(VENDOR_ID)).thenReturn(null);
        when(queries.recentSubOrders(VENDOR_ID, VendorDashboardService.RECENT_ORDERS_LIMIT)).thenReturn(List.of());
        when(queries.topProducts(VENDOR_ID, VendorDashboardService.TOP_PRODUCTS_LIMIT)).thenReturn(List.of());

        VendorDashboardResponse response = service.dashboard(VENDOR_ID);

        assertThat(response.ordersByStatus()).containsOnlyKeys(SubOrderStatus.PLACED, SubOrderStatus.PROCESSING,
            SubOrderStatus.SHIPPED, SubOrderStatus.DELIVERED, SubOrderStatus.CANCELLED);
        assertThat(response.ordersByStatus().values()).containsOnly(0L);
        assertThat(response.recentOrders()).isEmpty();
        assertThat(response.topProducts()).isEmpty();
    }
}
