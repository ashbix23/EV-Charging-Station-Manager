package com.evcharging.network.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record EnergyUpdateRequest(
        @NotNull @Positive BigDecimal energyKwh
) {
}
