package com.evcharging.network.billing;

import com.evcharging.network.session.ChargingSession;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "billing_records")
public class BillingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    private ChargingSession session;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal energyKwh;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal ratePerKwh;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost;

    @Column(nullable = false)
    private Instant generatedAt = Instant.now();

    protected BillingRecord() {
    }

    public BillingRecord(ChargingSession session, BigDecimal energyKwh, BigDecimal ratePerKwh, BigDecimal totalCost) {
        this.session = session;
        this.energyKwh = energyKwh;
        this.ratePerKwh = ratePerKwh;
        this.totalCost = totalCost;
    }

    public Long getId() {
        return id;
    }

    public ChargingSession getSession() {
        return session;
    }

    public BigDecimal getEnergyKwh() {
        return energyKwh;
    }

    public BigDecimal getRatePerKwh() {
        return ratePerKwh;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }
}
