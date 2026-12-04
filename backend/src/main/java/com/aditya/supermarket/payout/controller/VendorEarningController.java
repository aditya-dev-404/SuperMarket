package com.aditya.supermarket.payout.controller;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.payout.dto.EarningsSummaryResponse;
import com.aditya.supermarket.payout.dto.PayoutResponse;
import com.aditya.supermarket.payout.dto.VendorEarningResponse;
import com.aditya.supermarket.payout.service.VendorEarningService;
import com.aditya.supermarket.vendor.service.VendorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * A vendor's own earnings and payouts. Access is limited to VENDOR by the /api/v1/vendor/**
 * rule in SecurityConfig; the vendor is always resolved from the logged-in user by
 * VendorContext, never taken from the request.
 */
@RestController
@RequestMapping("/api/v1/vendor")
@RequiredArgsConstructor
public class VendorEarningController {

    private final VendorContext vendorContext;
    private final VendorEarningService vendorEarningService;

    @GetMapping("/earnings")
    public PagedResponse<VendorEarningResponse> earnings(@RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "20") int size) {
        return vendorEarningService.listEarnings(vendorId(), page, size);
    }

    @GetMapping("/earnings/summary")
    public EarningsSummaryResponse summary() {
        return vendorEarningService.summary(vendorId());
    }

    @GetMapping("/payouts")
    public PagedResponse<PayoutResponse> payouts(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return vendorEarningService.listPayouts(vendorId(), page, size);
    }

    private Long vendorId() {
        return vendorContext.requireApprovedVendor().getId();
    }
}
