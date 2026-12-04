package com.aditya.supermarket.dashboard.service;

import com.aditya.supermarket.dashboard.dto.VendorDashboardResponse;
import com.aditya.supermarket.dashboard.repository.DashboardQueryRepository;
import com.aditya.supermarket.payout.service.VendorEarningService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VendorDashboardService {

    static final int RECENT_ORDERS_LIMIT = 5;
    static final int TOP_PRODUCTS_LIMIT = 5;

    private final DashboardQueryRepository queries;
    private final VendorEarningService vendorEarningService;

    /**
     * @param vendorId the approved vendor resolved from the logged-in user, never from the request
     */
    @Transactional(readOnly = true)
    public VendorDashboardResponse dashboard(Long vendorId) {
        return new VendorDashboardResponse(
            queries.deliveredSalesOfVendor(vendorId),
            StatusCounts.zeroFilled(queries.countSubOrdersByStatus(vendorId)),
            vendorEarningService.summary(vendorId),
            queries.recentSubOrders(vendorId, RECENT_ORDERS_LIMIT),
            queries.topProducts(vendorId, TOP_PRODUCTS_LIMIT));
    }
}
