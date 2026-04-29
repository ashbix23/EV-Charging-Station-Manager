package com.evcharging.network.session;

import com.evcharging.network.billing.BillingRecord;
import com.evcharging.network.billing.BillingService;
import com.evcharging.network.charger.Charger;
import com.evcharging.network.charger.ChargerService;
import com.evcharging.network.charger.ChargerStatus;
import com.evcharging.network.common.NotFoundException;
import com.evcharging.network.realtime.ChargingEventPublisher;
import com.evcharging.network.realtime.ChargingEventType;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class ChargingSessionService {

    private final ChargingSessionRepository sessionRepository;
    private final ChargerService chargerService;
    private final BillingService billingService;
    private final ChargingEventPublisher eventPublisher;

    public ChargingSessionService(
            ChargingSessionRepository sessionRepository,
            ChargerService chargerService,
            @Lazy BillingService billingService,
            ChargingEventPublisher eventPublisher
    ) {
        this.sessionRepository = sessionRepository;
        this.chargerService = chargerService;
        this.billingService = billingService;
        this.eventPublisher = eventPublisher;
    }

    public List<ChargingSession> findAll() {
        return sessionRepository.findAll();
    }

    public ChargingSession findById(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Charging session " + id + " was not found"));
    }

    @Transactional
    public ChargingSession startSession(Long chargerId, String vehicleId) {
        Charger charger = chargerService.findById(chargerId);
        if (charger.getStatus() != ChargerStatus.AVAILABLE) {
            throw new IllegalStateException("Charger " + chargerId + " is not available");
        }
        sessionRepository.findByChargerAndStatus(charger, SessionStatus.ACTIVE)
                .ifPresent(active -> {
                    throw new IllegalStateException("Charger " + chargerId + " already has an active session");
                });

        ChargingSession session = sessionRepository.save(new ChargingSession(charger, vehicleId, Instant.now()));
        chargerService.updateStatus(chargerId, ChargerStatus.CHARGING);
        eventPublisher.publishChargerEvent(charger, ChargingEventType.CHARGING_STARTED, session.getId(), null);
        return session;
    }

    @Transactional
    public ChargingSession addEnergy(Long sessionId, BigDecimal energyKwh) {
        ChargingSession session = findById(sessionId);
        ensureActive(session);
        session.addEnergy(energyKwh);
        eventPublisher.publishChargerEvent(
                session.getCharger(),
                ChargingEventType.ENERGY_USAGE_UPDATED,
                session.getId(),
                session.getEnergyKwh()
        );
        return session;
    }

    @Transactional
    public BillingRecord stopSession(Long sessionId, BigDecimal finalEnergyKwh) {
        ChargingSession session = addEnergy(sessionId, finalEnergyKwh);
        session.complete(Instant.now());
        chargerService.updateStatus(session.getCharger().getId(), ChargerStatus.AVAILABLE);
        eventPublisher.publishChargerEvent(
                session.getCharger(),
                ChargingEventType.CHARGING_STOPPED,
                session.getId(),
                session.getEnergyKwh()
        );
        return billingService.createForSession(session);
    }

    private void ensureActive(ChargingSession session) {
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new IllegalStateException("Charging session " + session.getId() + " is not active");
        }
    }
}
