package com.evcharging.network.session;

import com.evcharging.network.billing.BillingRecord;
import com.evcharging.network.billing.BillingService;
import com.evcharging.network.charger.Charger;
import com.evcharging.network.charger.ChargerService;
import com.evcharging.network.charger.ChargerStatus;
import com.evcharging.network.realtime.ChargingEventPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChargingSessionServiceTest {

    private final ChargingSessionRepository sessionRepository = mock(ChargingSessionRepository.class);
    private final ChargerService chargerService = mock(ChargerService.class);
    private final BillingService billingService = mock(BillingService.class);
    private final ChargingEventPublisher eventPublisher = mock(ChargingEventPublisher.class);
    private final ChargingSessionService sessionService = new ChargingSessionService(
            sessionRepository,
            chargerService,
            billingService,
            eventPublisher
    );

    @Test
    void startsSessionOnlyWhenChargerIsAvailable() {
        Charger charger = chargerWithStatus(1L, ChargerStatus.AVAILABLE);
        when(chargerService.findById(1L)).thenReturn(charger);
        when(sessionRepository.findByChargerAndStatus(charger, SessionStatus.ACTIVE)).thenReturn(Optional.empty());
        when(sessionRepository.save(any(ChargingSession.class))).thenAnswer(invocation -> {
            ChargingSession session = invocation.getArgument(0);
            ReflectionTestUtils.setField(session, "id", 99L);
            return session;
        });

        ChargingSession session = sessionService.startSession(1L, "VIN-456");

        assertThat(session.getId()).isEqualTo(99L);
        assertThat(session.getStatus()).isEqualTo(SessionStatus.ACTIVE);
        verify(chargerService).updateStatus(1L, ChargerStatus.CHARGING);
    }

    @Test
    void rejectsStartWhenChargerIsNotAvailable() {
        Charger charger = chargerWithStatus(1L, ChargerStatus.OFFLINE);
        when(chargerService.findById(1L)).thenReturn(charger);

        assertThatThrownBy(() -> sessionService.startSession(1L, "VIN-456"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not available");
    }

    @Test
    void stopsSessionAndCreatesBillingRecord() {
        Charger charger = chargerWithStatus(1L, ChargerStatus.CHARGING);
        ChargingSession session = new ChargingSession(charger, "VIN-789", Instant.now());
        ReflectionTestUtils.setField(session, "id", 55L);
        BillingRecord record = new BillingRecord(session, new BigDecimal("12.500"), new BigDecimal("0.42"), new BigDecimal("5.25"));

        when(sessionRepository.findById(55L)).thenReturn(Optional.of(session));
        when(billingService.createForSession(session)).thenReturn(record);

        BillingRecord result = sessionService.stopSession(55L, new BigDecimal("12.500"));

        assertThat(result.getTotalCost()).isEqualByComparingTo("5.25");
        assertThat(session.getStatus()).isEqualTo(SessionStatus.COMPLETED);
        assertThat(session.getEnergyKwh()).isEqualByComparingTo("12.500");
        verify(chargerService).updateStatus(1L, ChargerStatus.AVAILABLE);
    }

    private Charger chargerWithStatus(Long id, ChargerStatus status) {
        Charger charger = new Charger("Test Station", "Test City", "CCS", new BigDecimal("150"));
        ReflectionTestUtils.setField(charger, "id", id);
        charger.setStatus(status);
        return charger;
    }
}
