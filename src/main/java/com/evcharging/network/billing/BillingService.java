package com.evcharging.network.billing;

import com.evcharging.network.common.NotFoundException;
import com.evcharging.network.session.ChargingSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class BillingService {

    private static final BigDecimal RATE_PER_KWH = new BigDecimal("0.42");

    private final BillingRepository billingRepository;

    public BillingService(BillingRepository billingRepository) {
        this.billingRepository = billingRepository;
    }

    public List<BillingRecord> findAll() {
        return billingRepository.findAll();
    }

    public BillingRecord findBySessionId(Long sessionId) {
        return billingRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new NotFoundException("Billing record for session " + sessionId + " was not found"));
    }

    @Transactional
    public BillingRecord createForSession(ChargingSession session) {
        return billingRepository.findBySessionId(session.getId())
                .orElseGet(() -> billingRepository.save(buildRecord(session)));
    }

    private BillingRecord buildRecord(ChargingSession session) {
        BigDecimal total = session.getEnergyKwh()
                .multiply(RATE_PER_KWH)
                .setScale(2, RoundingMode.HALF_UP);
        return new BillingRecord(session, session.getEnergyKwh(), RATE_PER_KWH, total);
    }
}
