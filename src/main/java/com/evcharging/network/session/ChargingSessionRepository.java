package com.evcharging.network.session;

import com.evcharging.network.charger.Charger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChargingSessionRepository extends JpaRepository<ChargingSession, Long> {

    Optional<ChargingSession> findByChargerAndStatus(Charger charger, SessionStatus status);
}
