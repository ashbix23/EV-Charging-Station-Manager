package com.evcharging.network.billing;

import com.evcharging.network.charger.Charger;
import com.evcharging.network.session.ChargingSession;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BillingServiceTest {

    private final BillingRepository billingRepository = mock(BillingRepository.class);
    private final BillingService billingService = new BillingService(billingRepository);

    @Test
    void createsUsageBasedBillingRecord() {
        Charger charger = new Charger("Test Station", "Test City", "CCS", new BigDecimal("150"));
        ReflectionTestUtils.setField(charger, "id", 7L);
        ChargingSession session = new ChargingSession(charger, "VIN-123", Instant.now());
        ReflectionTestUtils.setField(session, "id", 44L);
        session.addEnergy(new BigDecimal("18.250"));

        when(billingRepository.findBySessionId(44L)).thenReturn(Optional.empty());
        when(billingRepository.save(any(BillingRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BillingRecord record = billingService.createForSession(session);

        assertThat(record.getEnergyKwh()).isEqualByComparingTo("18.250");
        assertThat(record.getRatePerKwh()).isEqualByComparingTo("0.42");
        assertThat(record.getTotalCost()).isEqualByComparingTo("7.67");
    }
}
