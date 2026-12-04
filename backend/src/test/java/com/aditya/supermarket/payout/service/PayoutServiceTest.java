package com.aditya.supermarket.payout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.common.exception.ResourceNotFoundException;
import com.aditya.supermarket.order.entity.SubOrder;
import com.aditya.supermarket.payout.dto.PayoutResponse;
import com.aditya.supermarket.payout.dto.VendorBalanceResponse;
import com.aditya.supermarket.payout.entity.EarningStatus;
import com.aditya.supermarket.payout.entity.Payout;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import com.aditya.supermarket.payout.entity.VendorEarning;
import com.aditya.supermarket.payout.repository.PayoutRepository;
import com.aditya.supermarket.payout.repository.VendorBalance;
import com.aditya.supermarket.payout.repository.VendorEarningRepository;
import com.aditya.supermarket.user.entity.User;
import com.aditya.supermarket.user.repository.UserRepository;
import com.aditya.supermarket.vendor.entity.Vendor;
import com.aditya.supermarket.vendor.repository.VendorRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class PayoutServiceTest {

    private static final Long VENDOR_ID = 7L;
    private static final Long ADMIN_ID = 1L;
    private static final Instant NOW = Instant.parse("2026-11-10T10:00:00Z");

    @Mock
    private PayoutRepository payoutRepository;
    @Mock
    private VendorEarningRepository earningRepository;
    @Mock
    private VendorRepository vendorRepository;
    @Mock
    private UserRepository userRepository;

    private final Vendor vendor = mock(Vendor.class);
    private final User admin = mock(User.class);

    private PayoutService service;

    @BeforeEach
    void setUp() {
        service = new PayoutService(payoutRepository, earningRepository, vendorRepository, userRepository,
            Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private VendorEarning earning(String gross, String commission) {
        return VendorEarning.of(mock(SubOrder.class), vendor, new BigDecimal(gross), new BigDecimal("10"),
            new BigDecimal(commission));
    }

    @Test
    void createPayout_bundlesAllAvailableEarnings() {
        VendorEarning first = earning("1000", "100");
        VendorEarning second = earning("500", "50");
        when(vendorRepository.findById(VENDOR_ID)).thenReturn(Optional.of(vendor));
        when(earningRepository.findForUpdateByVendorIdAndStatus(VENDOR_ID, EarningStatus.AVAILABLE))
            .thenReturn(List.of(first, second));
        when(userRepository.getReferenceById(ADMIN_ID)).thenReturn(admin);
        when(payoutRepository.save(any(Payout.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayoutResponse response = service.createPayout(VENDOR_ID, ADMIN_ID);

        assertThat(response.amount()).isEqualByComparingTo("1350.00");
        assertThat(response.status()).isEqualTo(PayoutStatus.CREATED);
        ArgumentCaptor<Payout> saved = ArgumentCaptor.forClass(Payout.class);
        verify(payoutRepository).save(saved.capture());
        assertThat(saved.getValue().getCreatedBy()).isSameAs(admin);
        assertThat(first.getStatus()).isEqualTo(EarningStatus.IN_PAYOUT);
        assertThat(first.getPayout()).isSameAs(saved.getValue());
        assertThat(second.getStatus()).isEqualTo(EarningStatus.IN_PAYOUT);
    }

    @Test
    void createPayout_rejects_whenNothingAvailable() {
        when(vendorRepository.findById(VENDOR_ID)).thenReturn(Optional.of(vendor));
        when(earningRepository.findForUpdateByVendorIdAndStatus(VENDOR_ID, EarningStatus.AVAILABLE))
            .thenReturn(List.of());

        assertThatThrownBy(() -> service.createPayout(VENDOR_ID, ADMIN_ID))
            .isInstanceOf(BusinessRuleException.class);
        verify(payoutRepository, never()).save(any());
    }

    @Test
    void createPayout_throws_whenVendorMissing() {
        when(vendorRepository.findById(VENDOR_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createPayout(VENDOR_ID, ADMIN_ID))
            .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(earningRepository, payoutRepository);
    }

    @Test
    void markPaid_recordsReferenceAndTime() {
        Payout payout = Payout.create(vendor, new BigDecimal("900"), admin);
        when(payoutRepository.findForUpdateById(5L)).thenReturn(Optional.of(payout));

        PayoutResponse response = service.markPaid(5L, "UTR-1");

        assertThat(response.status()).isEqualTo(PayoutStatus.PAID);
        assertThat(response.reference()).isEqualTo("UTR-1");
        assertThat(response.paidAt()).isEqualTo(NOW);
    }

    @Test
    void markPaid_throws_whenPayoutMissing() {
        when(payoutRepository.findForUpdateById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.markPaid(5L, "UTR-1"))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void listPayouts_filtersByStatus_whenGiven() {
        Payout payout = Payout.create(vendor, new BigDecimal("900"), admin);
        when(payoutRepository.findByStatusWithVendor(eq(PayoutStatus.CREATED), any(Pageable.class)))
            .thenAnswer(invocation -> new PageImpl<>(List.of(payout), invocation.getArgument(1), 1));

        PagedResponse<PayoutResponse> response = service.listPayouts(PayoutStatus.CREATED, 0, 20);

        assertThat(response.content()).hasSize(1);
        verify(payoutRepository, never()).findAllWithVendor(any());
    }

    @Test
    void listPayouts_withoutStatus_listsEverything_andClampsPaging() {
        when(payoutRepository.findAllWithVendor(any(Pageable.class)))
            .thenAnswer(invocation -> new PageImpl<Payout>(List.of(), invocation.getArgument(0), 0));

        service.listPayouts(null, -3, 500);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(payoutRepository).findAllWithVendor(pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isZero();
        assertThat(pageable.getValue().getPageSize()).isEqualTo(50);
    }

    @Test
    void listBalances_mapsVendorTotals() {
        VendorBalance balance = mock(VendorBalance.class);
        when(balance.getVendorId()).thenReturn(VENDOR_ID);
        when(balance.getStoreName()).thenReturn("Fresh Mart");
        when(balance.getAvailableAmount()).thenReturn(new BigDecimal("1350.00"));
        when(balance.getEarningsCount()).thenReturn(2L);
        when(earningRepository.findBalancesByStatus(eq(EarningStatus.AVAILABLE), any(Pageable.class)))
            .thenAnswer(invocation -> new PageImpl<>(List.of(balance), invocation.getArgument(1), 1));

        PagedResponse<VendorBalanceResponse> response = service.listBalances(0, 20);

        VendorBalanceResponse row = response.content().get(0);
        assertThat(row.vendorId()).isEqualTo(VENDOR_ID);
        assertThat(row.storeName()).isEqualTo("Fresh Mart");
        assertThat(row.availableAmount()).isEqualByComparingTo("1350.00");
        assertThat(row.earningsCount()).isEqualTo(2L);
    }
}
