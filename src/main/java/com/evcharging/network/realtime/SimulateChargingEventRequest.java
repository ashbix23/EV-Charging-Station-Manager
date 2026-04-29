package com.evcharging.network.realtime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record SimulateChargingEventRequest(
        @NotNull Long chargerId,
        Long sessionId,
        @NotNull ChargingEventType type,
        @PositiveOrZero BigDecimal energyKwh
) {
}
