package com.aditya.supermarket.payout.service;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.payout.dto.EarningsSummaryResponse;
import com.aditya.supermarket.payout.dto.PayoutResponse;
import com.aditya.supermarket.payout.dto.VendorEarningResponse;
import com.aditya.supermarket.payout.entity.EarningStatus;
import com.aditya.supermarket.payout.entity.Payout;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import com.aditya.supermarket.payout.entity.VendorEarning;
import com.aditya.supermarket.payout.repository.EarningsTotals;
import com.aditya.supermarket.payout.repository.PayoutRepository;
import com.aditya.supermarket.payout.repository.VendorEarningRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Vendor side of payouts: a vendor's own earnings, totals and payout history.
 * Every method takes the vendor id the caller was resolved to, never an id from the request.
 */
@Service
@RequiredArgsConstructor
public class VendorEarningService {

    private final VendorEarningRepository earningRepository;
    private final PayoutRepository payoutRepository;

    @Transactional(readOnly = true)
    public PagedResponse<VendorEarningResponse> listEarnings(Long vendorId, int page, int size) {
        Pageable pageable = PayoutPaging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<VendorEarning> earnings = earningRepository.findDetailedByVendorId(vendorId, pageable);
        return toPagedResponse(earnings.map(VendorEarningResponse::from));
    }

    @Transactional(readOnly = true)
    public EarningsSummaryResponse summary(Long vendorId) {
        EarningsTotals totals = earningRepository.findTotalsByVendorId(
            vendorId, EarningStatus.AVAILABLE, PayoutStatus.CREATED, PayoutStatus.PAID);
        return new EarningsSummaryResponse(
            orZero(totals.getTotalGross()),
            orZero(totals.getTotalCommission()),
            orZero(totals.getTotalNet()),
            orZero(totals.getAvailableBalance()),
            orZero(totals.getInPayoutAmount()),
            orZero(totals.getPaidOutAmount()));
    }

    @Transactional(readOnly = true)
    public PagedResponse<PayoutResponse> listPayouts(Long vendorId, int page, int size) {
        Pageable pageable = PayoutPaging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Payout> payouts = payoutRepository.findByVendorIdWithVendor(vendorId, pageable);
        return toPagedResponse(payouts.map(PayoutResponse::from));
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static <T> PagedResponse<T> toPagedResponse(Page<T> page) {
        return PagedResponse.of(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
