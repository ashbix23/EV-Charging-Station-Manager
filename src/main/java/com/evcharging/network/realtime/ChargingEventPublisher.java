package com.evcharging.network.realtime;

import com.evcharging.network.charger.Charger;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

@Component
public class ChargingEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public ChargingEventPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publishChargerEvent(
            Charger charger,
            ChargingEventType type,
            Long sessionId,
            BigDecimal energyKwh
    ) {
        ChargingEvent event = new ChargingEvent(
                type,
                charger.getId(),
                sessionId,
                charger.getStatus(),
                energyKwh,
                messageFor(type, charger.getId(), sessionId),
                Instant.now()
        );
        messagingTemplate.convertAndSend("/topic/charging-events", event);
        messagingTemplate.convertAndSend("/topic/chargers/" + charger.getId(), event);
    }

    private String messageFor(ChargingEventType type, Long chargerId, Long sessionId) {
        return switch (type) {
            case CHARGER_CONNECTED -> "Charger " + chargerId + " connected to the network";
            case CHARGER_AVAILABLE -> "Charger " + chargerId + " is available";
            case CHARGING_STARTED -> "Charging started on charger " + chargerId + " for session " + sessionId;
            case ENERGY_USAGE_UPDATED -> "Energy usage update for charger " + chargerId + " session " + sessionId;
            case CHARGING_STOPPED -> "Charging stopped on charger " + chargerId + " for session " + sessionId;
            case CHARGER_OFFLINE -> "Charger " + chargerId + " went offline";
            case CHARGER_FAULTED -> "Charger " + chargerId + " reported a fault";
        };
    }
}
