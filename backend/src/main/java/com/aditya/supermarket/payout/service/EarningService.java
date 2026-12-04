package com.aditya.supermarket.payout.service;

import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.common.exception.ResourceNotFoundException;
import com.aditya.supermarket.order.entity.SubOrder;
import com.aditya.supermarket.order.entity.SubOrderStatus;
import com.aditya.supermarket.order.repository.SubOrderRepository;
import com.aditya.supermarket.payout.config.CommissionProperties;
import com.aditya.supermarket.payout.entity.VendorEarning;
import com.aditya.supermarket.payout.repository.VendorEarningRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Records what a vendor earns from a delivered sub-order.
 */
@Service
@RequiredArgsConstructor
public class EarningService {

    private final SubOrderRepository subOrderRepository;
    private final VendorEarningRepository earningRepository;
    private final CommissionProperties commissionProperties;

    /**
     * Creates the earning for a delivered sub-order. It joins the caller's transaction, so the
     * status change and the earning are saved together or not at all. Calling it again for the
     * same sub-order does nothing, which keeps the ledger at one row per sub-order.
     */
    @Transactional
    public void recordDelivery(Long subOrderId) {
        SubOrder subOrder = subOrderRepository.findById(subOrderId)
            .orElseThrow(() -> new ResourceNotFoundException("Sub-order not found"));
        if (subOrder.getStatus() != SubOrderStatus.DELIVERED) {
            throw new BusinessRuleException("Only a delivered sub-order can earn commission");
        }
        if (earningRepository.existsBySubOrderId(subOrderId)) {
            return;
        }
        BigDecimal rate = commissionProperties.ratePercent();
        BigDecimal gross = subOrder.getSubtotal();
        CommissionCalculator.Split split = CommissionCalculator.split(gross, rate);
        earningRepository.save(VendorEarning.of(subOrder, subOrder.getVendor(), gross, rate, split.commission()));
    }
}
