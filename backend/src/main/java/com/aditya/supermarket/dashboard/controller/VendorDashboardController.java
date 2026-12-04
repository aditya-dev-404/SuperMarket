package com.aditya.supermarket.dashboard.controller;

import com.aditya.supermarket.dashboard.dto.VendorDashboardResponse;
import com.aditya.supermarket.dashboard.service.VendorDashboardService;
import com.aditya.supermarket.vendor.service.VendorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Vendor dashboard. Access is limited to VENDOR by the /api/v1/vendor/** rule in SecurityConfig;
 * the vendor is resolved from the logged-in user by VendorContext.
 */
@RestController
@RequestMapping("/api/v1/vendor/dashboard")
@RequiredArgsConstructor
public class VendorDashboardController {

    private final VendorContext vendorContext;
    private final VendorDashboardService dashboardService;

    @GetMapping
    public VendorDashboardResponse dashboard() {
        return dashboardService.dashboard(vendorContext.requireApprovedVendor().getId());
    }
}
