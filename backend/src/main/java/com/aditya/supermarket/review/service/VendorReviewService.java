package com.aditya.supermarket.review.service;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.review.dto.VendorReviewResponse;
import com.aditya.supermarket.review.repository.ReviewModerationQueryRepository;
import com.aditya.supermarket.vendor.service.VendorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read-only view of the reviews on the logged-in vendor's own products. */
@Service
@RequiredArgsConstructor
public class VendorReviewService {

    private static final int MAX_PAGE_SIZE = 50;

    private final VendorContext vendorContext;
    private final ReviewModerationQueryRepository moderationQueryRepository;

    @Transactional(readOnly = true)
    public PagedResponse<VendorReviewResponse> list(Long productId, int page, int size) {
        Long vendorId = vendorContext.requireApprovedVendor().getId();
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        var content =
            moderationQueryRepository.findForVendor(
                vendorId, productId, safeSize, (long) safePage * safeSize);
        long total = moderationQueryRepository.countForVendor(vendorId, productId);
        return PagedResponse.of(content, safePage, safeSize, total);
    }
}
