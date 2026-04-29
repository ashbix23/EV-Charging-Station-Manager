package com.evcharging.network.charger;

import com.evcharging.network.common.NotFoundException;
import com.evcharging.network.dto.CreateChargerRequest;
import com.evcharging.network.realtime.ChargingEventPublisher;
import com.evcharging.network.realtime.ChargingEventType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChargerService {

    private final ChargerRepository chargerRepository;
    private final ChargingEventPublisher eventPublisher;

    public ChargerService(ChargerRepository chargerRepository, ChargingEventPublisher eventPublisher) {
        this.chargerRepository = chargerRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<Charger> findAll() {
        return chargerRepository.findAll();
    }

    public Charger findById(Long id) {
        return chargerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Charger " + id + " was not found"));
    }

    @Transactional
    public Charger create(CreateChargerRequest request) {
        Charger charger = chargerRepository.save(new Charger(
                request.stationName(),
                request.location(),
                request.connectorType(),
                request.maxKw()
        ));
        eventPublisher.publishChargerEvent(charger, ChargingEventType.CHARGER_CONNECTED, null, null);
        return charger;
    }

    @Transactional
    public Charger updateStatus(Long id, ChargerStatus status) {
        Charger charger = findById(id);
        charger.setStatus(status);
        eventPublisher.publishChargerEvent(charger, eventTypeFor(status), null, null);
        return charger;
    }

    private ChargingEventType eventTypeFor(ChargerStatus status) {
        return switch (status) {
            case AVAILABLE -> ChargingEventType.CHARGER_AVAILABLE;
            case CHARGING -> ChargingEventType.CHARGING_STARTED;
            case OFFLINE -> ChargingEventType.CHARGER_OFFLINE;
            case FAULTED -> ChargingEventType.CHARGER_FAULTED;
        };
    }
}
