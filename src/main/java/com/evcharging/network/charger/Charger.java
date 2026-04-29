package com.evcharging.network.charger;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "chargers")
public class Charger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String stationName;

    @NotBlank
    @Column(nullable = false)
    private String location;

    @NotBlank
    @Column(nullable = false)
    private String connectorType;

    @NotNull
    @DecimalMin("1.0")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal maxKw;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChargerStatus status = ChargerStatus.AVAILABLE;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Charger() {
    }

    public Charger(String stationName, String location, String connectorType, BigDecimal maxKw) {
        this.stationName = stationName;
        this.location = location;
        this.connectorType = connectorType;
        this.maxKw = maxKw;
    }

    public Long getId() {
        return id;
    }

    public String getStationName() {
        return stationName;
    }

    public String getLocation() {
        return location;
    }

    public String getConnectorType() {
        return connectorType;
    }

    public BigDecimal getMaxKw() {
        return maxKw;
    }

    public ChargerStatus getStatus() {
        return status;
    }

    public void setStatus(ChargerStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
