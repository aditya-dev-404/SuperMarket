package com.aditya.supermarket.payout.entity;

import com.aditya.supermarket.common.entity.BaseEntity;
import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.order.entity.SubOrder;
import com.aditya.supermarket.vendor.entity.Vendor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.Getter;

/**
 * Ledger row created when a sub-order is delivered: how much the vendor sold, how much
 * commission the platform keeps and what the vendor is owed. The commission rate used is
 * stored so later rate changes never alter past earnings.
 */
@Entity
@Table(name = "vendor_earnings")
@Getter
public class VendorEarning extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sub_order_id", nullable = false, updatable = false)
    private SubOrder subOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendor_id", nullable = false, updatable = false)
    private Vendor vendor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payout_id")
    private Payout payout;

    @Column(name = "gross_amount", nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal grossAmount;

    @Column(name = "commission_rate", nullable = false, precision = 5, scale = 2, updatable = false)
    private BigDecimal commissionRate;

    @Column(name = "commission_amount", nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal commissionAmount;

    @Column(name = "net_amount", nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal netAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EarningStatus status;

    protected VendorEarning() {
    }

    /**
     * Builds an available earning. The net amount is derived here so that
     * {@code net = gross - commission} always holds, as the database also enforces.
     */
    public static VendorEarning of(SubOrder subOrder, Vendor vendor, BigDecimal grossAmount,
                                   BigDecimal commissionRate, BigDecimal commissionAmount) {
        VendorEarning earning = new VendorEarning();
        earning.subOrder = subOrder;
        earning.vendor = vendor;
        earning.grossAmount = grossAmount.setScale(2, RoundingMode.HALF_UP);
        earning.commissionRate = commissionRate.setScale(2, RoundingMode.HALF_UP);
        earning.commissionAmount = commissionAmount.setScale(2, RoundingMode.HALF_UP);
        earning.netAmount = earning.grossAmount.subtract(earning.commissionAmount);
        earning.status = EarningStatus.AVAILABLE;
        return earning;
    }

    /**
     * Moves this earning into a payout. An earning can only be paid out once.
     */
    public void attachToPayout(Payout payout) {
        if (status != EarningStatus.AVAILABLE) {
            throw new BusinessRuleException("Earning is already part of a payout");
        }
        this.payout = payout;
        this.status = EarningStatus.IN_PAYOUT;
    }
}
