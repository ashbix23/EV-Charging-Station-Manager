package com.evcharging.network.dto;

import com.evcharging.network.billing.BillingRecord;

import java.math.BigDecimal;
import java.time.Instant;

public record BillingRecordResponse(
        Long id,
        Long sessionId,
        Long chargerId,
        String vehicleId,
        BigDecimal energyKwh,
        BigDecimal ratePerKwh,
        BigDecimal totalCost,
        Instant generatedAt
) {
    public static BillingRecordResponse from(BillingRecord record) {
        return new BillingRecordResponse(
                record.getId(),
                record.getSession().getId(),
                record.getSession().getCharger().getId(),
                record.getSession().getVehicleId(),
                record.getEnergyKwh(),
                record.getRatePerKwh(),
                record.getTotalCost(),
                record.getGeneratedAt()
        );
    }
}
