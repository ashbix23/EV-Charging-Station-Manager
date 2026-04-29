package com.evcharging.network.realtime;

import com.evcharging.network.charger.Charger;
import com.evcharging.network.charger.ChargerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class ChargingEventController {

    private final ChargerService chargerService;
    private final ChargingEventPublisher eventPublisher;

    public ChargingEventController(ChargerService chargerService, ChargingEventPublisher eventPublisher) {
        this.chargerService = chargerService;
        this.eventPublisher = eventPublisher;
    }

    @PostMapping("/simulate")
    public void simulate(@Valid @RequestBody SimulateChargingEventRequest request) {
        Charger charger = chargerService.findById(request.chargerId());
        eventPublisher.publishChargerEvent(charger, request.type(), request.sessionId(), request.energyKwh());
    }
}
