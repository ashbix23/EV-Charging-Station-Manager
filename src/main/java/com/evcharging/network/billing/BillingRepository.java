package com.evcharging.network.billing;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BillingRepository extends JpaRepository<BillingRecord, Long> {

    Optional<BillingRecord> findBySessionId(Long sessionId);
}
