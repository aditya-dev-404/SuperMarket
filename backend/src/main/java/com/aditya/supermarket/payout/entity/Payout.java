package com.aditya.supermarket.payout.entity;

import com.aditya.supermarket.common.entity.BaseEntity;
import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.user.entity.User;
import com.aditya.supermarket.vendor.entity.Vendor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import lombok.Getter;

/**
 * Money the admin pays out to a vendor. Created from the vendor's available earnings and
 * later marked as paid once the transfer is done.
 */
@Entity
@Table(name = "payouts")
@Getter
public class Payout extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendor_id", nullable = false, updatable = false)
    private Vendor vendor;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PayoutStatus status;

    @Column(length = 100)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private User createdBy;

    @Column(name = "paid_at")
    private Instant paidAt;

    protected Payout() {
    }

    public static Payout create(Vendor vendor, BigDecimal amount, User createdBy) {
        if (amount == null || amount.signum() <= 0) {
            throw new BusinessRuleException("Payout amount must be greater than zero");
        }
        Payout payout = new Payout();
        payout.vendor = vendor;
        payout.amount = amount.setScale(2, RoundingMode.HALF_UP);
        payout.createdBy = createdBy;
        payout.status = PayoutStatus.CREATED;
        return payout;
    }

    public void markPaid(String paymentReference, Instant now) {
        if (status == PayoutStatus.PAID) {
            throw new BusinessRuleException("Payout is already marked as paid");
        }
        if (paymentReference == null || paymentReference.isBlank()) {
            throw new BusinessRuleException("A payment reference is required to mark a payout as paid");
        }
        this.reference = paymentReference.trim();
        this.paidAt = now;
        this.status = PayoutStatus.PAID;
    }
}
