package com.evcharging.network.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateChargerRequest(
        @NotBlank String stationName,
        @NotBlank String location,
        @NotBlank String connectorType,
        @NotNull @DecimalMin("1.0") BigDecimal maxKw
) {
}
