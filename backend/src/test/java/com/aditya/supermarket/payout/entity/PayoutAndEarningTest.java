package com.aditya.supermarket.payout.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.order.entity.SubOrder;
import com.aditya.supermarket.user.entity.User;
import com.aditya.supermarket.vendor.entity.Vendor;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PayoutAndEarningTest {

    private final Vendor vendor = mock(Vendor.class);
    private final User admin = mock(User.class);

    @Test
    void earning_derivesNetFromGrossAndCommission() {
        VendorEarning earning = VendorEarning.of(mock(SubOrder.class), vendor,
            new BigDecimal("500"), new BigDecimal("10"), new BigDecimal("50"));

        assertThat(earning.getNetAmount()).isEqualByComparingTo("450.00");
        assertThat(earning.getStatus()).isEqualTo(EarningStatus.AVAILABLE);
        assertThat(earning.getPayout()).isNull();
    }

    @Test
    void payout_startsAsCreated_withTwoDecimalAmount() {
        Payout payout = Payout.create(vendor, new BigDecimal("1234.5"), admin);

        assertThat(payout.getStatus()).isEqualTo(PayoutStatus.CREATED);
        assertThat(payout.getAmount()).isEqualByComparingTo("1234.50");
        assertThat(payout.getReference()).isNull();
        assertThat(payout.getPaidAt()).isNull();
    }

    @Test
    void payout_rejectsZeroAmount() {
        assertThatThrownBy(() -> Payout.create(vendor, BigDecimal.ZERO, admin))
            .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void markPaid_storesTrimmedReferenceAndTime() {
        Payout payout = Payout.create(vendor, new BigDecimal("100"), admin);
        Instant now = Instant.parse("2026-11-10T10:00:00Z");

        payout.markPaid("  UTR123  ", now);

        assertThat(payout.getStatus()).isEqualTo(PayoutStatus.PAID);
        assertThat(payout.getReference()).isEqualTo("UTR123");
        assertThat(payout.getPaidAt()).isEqualTo(now);
    }

    @Test
    void markPaid_rejectsBlankReference() {
        Payout payout = Payout.create(vendor, new BigDecimal("100"), admin);

        assertThatThrownBy(() -> payout.markPaid("  ", Instant.now()))
            .isInstanceOf(BusinessRuleException.class);
        assertThat(payout.getStatus()).isEqualTo(PayoutStatus.CREATED);
    }

    @Test
    void attachToPayout_movesEarningIntoPayout() {
        VendorEarning earning = VendorEarning.of(mock(SubOrder.class), vendor,
            new BigDecimal("500"), new BigDecimal("10"), new BigDecimal("50"));
        Payout payout = Payout.create(vendor, new BigDecimal("450"), admin);

        earning.attachToPayout(payout);

        assertThat(earning.getStatus()).isEqualTo(EarningStatus.IN_PAYOUT);
        assertThat(earning.getPayout()).isSameAs(payout);
    }

    @Test
    void attachToPayout_rejectsEarningAlreadyPaidOut() {
        VendorEarning earning = VendorEarning.of(mock(SubOrder.class), vendor,
            new BigDecimal("500"), new BigDecimal("10"), new BigDecimal("50"));
        Payout first = Payout.create(vendor, new BigDecimal("450"), admin);
        earning.attachToPayout(first);

        assertThatThrownBy(() -> earning.attachToPayout(Payout.create(vendor, new BigDecimal("450"), admin)))
            .isInstanceOf(BusinessRuleException.class);
        assertThat(earning.getPayout()).isSameAs(first);
    }

    @Test
    void markPaid_rejectsSecondPayment() {
        Payout payout = Payout.create(vendor, new BigDecimal("100"), admin);
        payout.markPaid("UTR1", Instant.now());

        assertThatThrownBy(() -> payout.markPaid("UTR2", Instant.now()))
            .isInstanceOf(BusinessRuleException.class);
        assertThat(payout.getReference()).isEqualTo("UTR1");
    }
}
