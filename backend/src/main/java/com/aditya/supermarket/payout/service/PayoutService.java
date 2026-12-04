package com.aditya.supermarket.payout.service;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.common.exception.ResourceNotFoundException;
import com.aditya.supermarket.payout.dto.PayoutResponse;
import com.aditya.supermarket.payout.dto.VendorBalanceResponse;
import com.aditya.supermarket.payout.entity.EarningStatus;
import com.aditya.supermarket.payout.entity.Payout;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import com.aditya.supermarket.payout.entity.VendorEarning;
import com.aditya.supermarket.payout.repository.PayoutRepository;
import com.aditya.supermarket.payout.repository.VendorBalance;
import com.aditya.supermarket.payout.repository.VendorEarningRepository;
import com.aditya.supermarket.user.repository.UserRepository;
import com.aditya.supermarket.vendor.entity.Vendor;
import com.aditya.supermarket.vendor.repository.VendorRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Admin side of payouts: see what each vendor is owed, pay it out, record the transfer.
 */
@Service
@RequiredArgsConstructor
public class PayoutService {

    private final PayoutRepository payoutRepository;
    private final VendorEarningRepository earningRepository;
    private final VendorRepository vendorRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public PagedResponse<VendorBalanceResponse> listBalances(int page, int size) {
        Pageable pageable = PayoutPaging.of(page, size, Sort.unsorted());
        Page<VendorBalance> balances = earningRepository.findBalancesByStatus(EarningStatus.AVAILABLE, pageable);
        return toPagedResponse(balances.map(VendorBalanceResponse::from));
    }

    /**
     * Bundles every available earning of the vendor into one payout. The earnings are locked
     * first, so the same earning can never end up in two payouts.
     */
    @Transactional
    public PayoutResponse createPayout(Long vendorId, Long adminUserId) {
        Vendor vendor = vendorRepository.findById(vendorId)
            .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
        List<VendorEarning> earnings =
            earningRepository.findForUpdateByVendorIdAndStatus(vendorId, EarningStatus.AVAILABLE);
        if (earnings.isEmpty()) {
            throw new BusinessRuleException("Vendor has no available earnings to pay out");
        }
        BigDecimal total = earnings.stream()
            .map(VendorEarning::getNetAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        Payout payout = payoutRepository.save(
            Payout.create(vendor, total, userRepository.getReferenceById(adminUserId)));
        earnings.forEach(earning -> earning.attachToPayout(payout));
        return PayoutResponse.from(payout);
    }

    @Transactional
    public PayoutResponse markPaid(Long payoutId, String reference) {
        Payout payout = payoutRepository.findForUpdateById(payoutId)
            .orElseThrow(() -> new ResourceNotFoundException("Payout not found"));
        payout.markPaid(reference, clock.instant());
        return PayoutResponse.from(payout);
    }

    /**
     * @param status optional filter; null lists payouts of every status
     */
    @Transactional(readOnly = true)
    public PagedResponse<PayoutResponse> listPayouts(PayoutStatus status, int page, int size) {
        Pageable pageable = PayoutPaging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Payout> payouts = status == null
            ? payoutRepository.findAllWithVendor(pageable)
            : payoutRepository.findByStatusWithVendor(status, pageable);
        return toPagedResponse(payouts.map(PayoutResponse::from));
    }

    private static <T> PagedResponse<T> toPagedResponse(Page<T> page) {
        return PagedResponse.of(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
