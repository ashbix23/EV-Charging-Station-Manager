package com.evcharging.network.dto;

import com.evcharging.network.session.ChargingSession;
import com.evcharging.network.session.SessionStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record ChargingSessionResponse(
        Long id,
        Long chargerId,
        String vehicleId,
        Instant startedAt,
        Instant stoppedAt,
        BigDecimal energyKwh,
        SessionStatus status
) {
    public static ChargingSessionResponse from(ChargingSession session) {
        return new ChargingSessionResponse(
                session.getId(),
                session.getCharger().getId(),
                session.getVehicleId(),
                session.getStartedAt(),
                session.getStoppedAt(),
                session.getEnergyKwh(),
                session.getStatus()
        );
    }
}
