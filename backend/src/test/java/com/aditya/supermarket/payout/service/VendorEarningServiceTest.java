package com.aditya.supermarket.payout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aditya.supermarket.payout.dto.EarningsSummaryResponse;
import com.aditya.supermarket.payout.entity.EarningStatus;
import com.aditya.supermarket.payout.entity.Payout;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import com.aditya.supermarket.payout.entity.VendorEarning;
import com.aditya.supermarket.payout.repository.EarningsTotals;
import com.aditya.supermarket.payout.repository.PayoutRepository;
import com.aditya.supermarket.payout.repository.VendorEarningRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class VendorEarningServiceTest {

    private static final Long VENDOR_ID = 7L;

    @Mock
    private VendorEarningRepository earningRepository;
    @Mock
    private PayoutRepository payoutRepository;

    private VendorEarningService service;

    @BeforeEach
    void setUp() {
        service = new VendorEarningService(earningRepository, payoutRepository);
    }

    @Test
    void summary_mapsTotals() {
        EarningsTotals totals = mock(EarningsTotals.class);
        when(totals.getTotalGross()).thenReturn(new BigDecimal("2000.00"));
        when(totals.getTotalCommission()).thenReturn(new BigDecimal("200.00"));
        when(totals.getTotalNet()).thenReturn(new BigDecimal("1800.00"));
        when(totals.getAvailableBalance()).thenReturn(new BigDecimal("900.00"));
        when(totals.getInPayoutAmount()).thenReturn(new BigDecimal("450.00"));
        when(totals.getPaidOutAmount()).thenReturn(new BigDecimal("450.00"));
        when(earningRepository.findTotalsByVendorId(VENDOR_ID, EarningStatus.AVAILABLE, PayoutStatus.CREATED,
            PayoutStatus.PAID)).thenReturn(totals);

        EarningsSummaryResponse summary = service.summary(VENDOR_ID);

        assertThat(summary.totalGross()).isEqualByComparingTo("2000.00");
        assertThat(summary.totalCommission()).isEqualByComparingTo("200.00");
        assertThat(summary.totalNet()).isEqualByComparingTo("1800.00");
        assertThat(summary.availableBalance()).isEqualByComparingTo("900.00");
        assertThat(summary.inPayoutAmount()).isEqualByComparingTo("450.00");
        assertThat(summary.paidOutAmount()).isEqualByComparingTo("450.00");
    }

    @Test
    void summary_returnsZeros_whenVendorHasNoEarnings() {
        EarningsTotals empty = mock(EarningsTotals.class);
        when(earningRepository.findTotalsByVendorId(VENDOR_ID, EarningStatus.AVAILABLE, PayoutStatus.CREATED,
            PayoutStatus.PAID)).thenReturn(empty);

        EarningsSummaryResponse summary = service.summary(VENDOR_ID);

        assertThat(summary.totalNet()).isEqualByComparingTo("0");
        assertThat(summary.availableBalance()).isEqualByComparingTo("0");
        assertThat(summary.paidOutAmount()).isEqualByComparingTo("0");
    }

    @Test
    void listEarnings_isScopedToVendor_andClampsPageSize() {
        when(earningRepository.findDetailedByVendorId(eq(VENDOR_ID), any(Pageable.class)))
            .thenAnswer(invocation -> new PageImpl<VendorEarning>(List.of(), invocation.getArgument(1), 0));

        service.listEarnings(VENDOR_ID, 2, 1000);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(earningRepository).findDetailedByVendorId(eq(VENDOR_ID), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isEqualTo(2);
        assertThat(pageable.getValue().getPageSize()).isEqualTo(50);
    }

    @Test
    void listPayouts_isScopedToVendor() {
        when(payoutRepository.findByVendorIdWithVendor(eq(VENDOR_ID), any(Pageable.class)))
            .thenAnswer(invocation -> new PageImpl<Payout>(List.of(), invocation.getArgument(1), 0));

        service.listPayouts(VENDOR_ID, 0, 20);

        verify(payoutRepository).findByVendorIdWithVendor(eq(VENDOR_ID), any(Pageable.class));
    }
}
