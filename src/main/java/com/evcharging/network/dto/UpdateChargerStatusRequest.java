package com.evcharging.network.dto;

import com.evcharging.network.charger.ChargerStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateChargerStatusRequest(@NotNull ChargerStatus status) {
}
