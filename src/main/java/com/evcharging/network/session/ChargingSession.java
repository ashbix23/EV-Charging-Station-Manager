package com.evcharging.network.session;

import com.evcharging.network.charger.Charger;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "charging_sessions")
public class ChargingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Charger charger;

    @Column(nullable = false)
    private String vehicleId;

    @Column(nullable = false)
    private Instant startedAt;

    private Instant stoppedAt;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal energyKwh = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.ACTIVE;

    protected ChargingSession() {
    }

    public ChargingSession(Charger charger, String vehicleId, Instant startedAt) {
        this.charger = charger;
        this.vehicleId = vehicleId;
        this.startedAt = startedAt;
    }

    public Long getId() {
        return id;
    }

    public Charger getCharger() {
        return charger;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getStoppedAt() {
        return stoppedAt;
    }

    public BigDecimal getEnergyKwh() {
        return energyKwh;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void addEnergy(BigDecimal kwh) {
        this.energyKwh = this.energyKwh.add(kwh);
    }

    public void complete(Instant stoppedAt) {
        this.stoppedAt = stoppedAt;
        this.status = SessionStatus.COMPLETED;
    }
}
