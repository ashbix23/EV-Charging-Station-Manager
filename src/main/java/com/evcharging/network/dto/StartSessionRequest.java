package com.evcharging.network.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StartSessionRequest(
        @NotNull Long chargerId,
        @NotBlank String vehicleId
) {
}
