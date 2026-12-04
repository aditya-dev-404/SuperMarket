package com.aditya.supermarket.payout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.aditya.supermarket.common.exception.BusinessRuleException;
import com.aditya.supermarket.common.exception.ResourceNotFoundException;
import com.aditya.supermarket.order.entity.SubOrder;
import com.aditya.supermarket.order.entity.SubOrderStatus;
import com.aditya.supermarket.order.repository.SubOrderRepository;
import com.aditya.supermarket.payout.config.CommissionProperties;
import com.aditya.supermarket.payout.entity.EarningStatus;
import com.aditya.supermarket.payout.entity.VendorEarning;
import com.aditya.supermarket.payout.repository.VendorEarningRepository;
import com.aditya.supermarket.vendor.entity.Vendor;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EarningServiceTest {

    private static final Long SUB_ORDER_ID = 42L;

    @Mock
    private SubOrderRepository subOrderRepository;
    @Mock
    private VendorEarningRepository earningRepository;

    private EarningService service;

    @BeforeEach
    void setUp() {
        service = new EarningService(subOrderRepository, earningRepository,
            new CommissionProperties(new BigDecimal("10")));
    }

    @Test
    void recordDelivery_savesEarningWithRateSnapshot() {
        Vendor vendor = mock(Vendor.class);
        SubOrder subOrder = mock(SubOrder.class);
        when(subOrder.getStatus()).thenReturn(SubOrderStatus.DELIVERED);
        when(subOrder.getSubtotal()).thenReturn(new BigDecimal("1999.99"));
        when(subOrder.getVendor()).thenReturn(vendor);
        when(subOrderRepository.findById(SUB_ORDER_ID)).thenReturn(Optional.of(subOrder));
        when(earningRepository.existsBySubOrderId(SUB_ORDER_ID)).thenReturn(false);

        service.recordDelivery(SUB_ORDER_ID);

        ArgumentCaptor<VendorEarning> saved = ArgumentCaptor.forClass(VendorEarning.class);
        verify(earningRepository).save(saved.capture());
        VendorEarning earning = saved.getValue();
        assertThat(earning.getSubOrder()).isSameAs(subOrder);
        assertThat(earning.getVendor()).isSameAs(vendor);
        assertThat(earning.getGrossAmount()).isEqualByComparingTo("1999.99");
        assertThat(earning.getCommissionRate()).isEqualByComparingTo("10.00");
        assertThat(earning.getCommissionAmount()).isEqualByComparingTo("200.00");
        assertThat(earning.getNetAmount()).isEqualByComparingTo("1799.99");
        assertThat(earning.getStatus()).isEqualTo(EarningStatus.AVAILABLE);
    }

    @Test
    void recordDelivery_doesNothing_whenEarningAlreadyExists() {
        SubOrder subOrder = mock(SubOrder.class);
        when(subOrder.getStatus()).thenReturn(SubOrderStatus.DELIVERED);
        when(subOrderRepository.findById(SUB_ORDER_ID)).thenReturn(Optional.of(subOrder));
        when(earningRepository.existsBySubOrderId(SUB_ORDER_ID)).thenReturn(true);

        service.recordDelivery(SUB_ORDER_ID);

        verify(earningRepository, never()).save(any());
    }

    @Test
    void recordDelivery_rejects_whenSubOrderNotDelivered() {
        SubOrder subOrder = mock(SubOrder.class);
        when(subOrder.getStatus()).thenReturn(SubOrderStatus.SHIPPED);
        when(subOrderRepository.findById(SUB_ORDER_ID)).thenReturn(Optional.of(subOrder));

        assertThatThrownBy(() -> service.recordDelivery(SUB_ORDER_ID))
            .isInstanceOf(BusinessRuleException.class);
        verifyNoInteractions(earningRepository);
    }

    @Test
    void recordDelivery_throws_whenSubOrderMissing() {
        when(subOrderRepository.findById(SUB_ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.recordDelivery(SUB_ORDER_ID))
            .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(earningRepository);
    }
}
