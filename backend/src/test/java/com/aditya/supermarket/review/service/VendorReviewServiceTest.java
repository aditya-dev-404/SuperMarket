package com.aditya.supermarket.review.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aditya.supermarket.review.repository.ReviewModerationQueryRepository;
import com.aditya.supermarket.vendor.entity.Vendor;
import com.aditya.supermarket.vendor.service.VendorContext;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VendorReviewServiceTest {

    private static final long VENDOR_ID = 5L;

    @Mock private VendorContext vendorContext;
    @Mock private ReviewModerationQueryRepository moderationQueryRepository;
    @Mock private Vendor vendor;

    private VendorReviewService vendorReviewService;

    @BeforeEach
    void setUp() {
        vendorReviewService = new VendorReviewService(vendorContext, moderationQueryRepository);
        when(vendorContext.requireApprovedVendor()).thenReturn(vendor);
        when(vendor.getId()).thenReturn(VENDOR_ID);
    }

    @Test
    void list_queriesOnlyTheLoggedInVendorsReviews() {
        when(moderationQueryRepository.findForVendor(VENDOR_ID, 10L, 20, 40L)).thenReturn(List.of());
        when(moderationQueryRepository.countForVendor(VENDOR_ID, 10L)).thenReturn(0L);

        vendorReviewService.list(10L, 2, 20);

        verify(moderationQueryRepository).findForVendor(VENDOR_ID, 10L, 20, 40L);
    }

    @Test
    void list_clampsPageSize() {
        when(moderationQueryRepository.findForVendor(VENDOR_ID, null, 50, 0L)).thenReturn(List.of());
        when(moderationQueryRepository.countForVendor(VENDOR_ID, null)).thenReturn(0L);

        vendorReviewService.list(null, -1, 500);

        verify(moderationQueryRepository).findForVendor(VENDOR_ID, null, 50, 0L);
    }
}
