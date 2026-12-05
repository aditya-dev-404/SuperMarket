package com.aditya.supermarket.review.controller;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.review.dto.VendorReviewResponse;
import com.aditya.supermarket.review.service.VendorReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Read-only reviews of the vendor's own products (VENDOR only via SecurityConfig). */
@RestController
@RequestMapping("/api/v1/vendor/reviews")
@RequiredArgsConstructor
public class VendorReviewController {

    private final VendorReviewService vendorReviewService;

    @GetMapping
    public PagedResponse<VendorReviewResponse> list(
        @RequestParam(required = false) Long productId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        return vendorReviewService.list(productId, page, size);
    }
}
