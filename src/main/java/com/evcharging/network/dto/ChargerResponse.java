package com.evcharging.network.dto;

import com.evcharging.network.charger.Charger;
import com.evcharging.network.charger.ChargerStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record ChargerResponse(
        Long id,
        String stationName,
        String location,
        String connectorType,
        BigDecimal maxKw,
        ChargerStatus status,
        Instant createdAt
) {
    public static ChargerResponse from(Charger charger) {
        return new ChargerResponse(
                charger.getId(),
                charger.getStationName(),
                charger.getLocation(),
                charger.getConnectorType(),
                charger.getMaxKw(),
                charger.getStatus(),
                charger.getCreatedAt()
        );
    }
}
