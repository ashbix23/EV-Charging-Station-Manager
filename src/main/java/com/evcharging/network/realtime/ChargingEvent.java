package com.evcharging.network.realtime;

import com.evcharging.network.charger.ChargerStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record ChargingEvent(
        ChargingEventType type,
        Long chargerId,
        Long sessionId,
        ChargerStatus chargerStatus,
        BigDecimal energyKwh,
        String message,
        Instant occurredAt
) {
}
