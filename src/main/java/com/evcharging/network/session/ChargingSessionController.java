package com.evcharging.network.session;

import com.evcharging.network.dto.BillingRecordResponse;
import com.evcharging.network.dto.ChargingSessionResponse;
import com.evcharging.network.dto.EnergyUpdateRequest;
import com.evcharging.network.dto.StartSessionRequest;
import com.evcharging.network.dto.StopSessionRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class ChargingSessionController {

    private final ChargingSessionService sessionService;

    public ChargingSessionController(ChargingSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public List<ChargingSessionResponse> listSessions() {
        return sessionService.findAll().stream().map(ChargingSessionResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ChargingSessionResponse getSession(@PathVariable Long id) {
        return ChargingSessionResponse.from(sessionService.findById(id));
    }

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    public ChargingSessionResponse start(@Valid @RequestBody StartSessionRequest request) {
        return ChargingSessionResponse.from(sessionService.startSession(request.chargerId(), request.vehicleId()));
    }

    @PostMapping("/{id}/energy")
    public ChargingSessionResponse addEnergy(
            @PathVariable Long id,
            @Valid @RequestBody EnergyUpdateRequest request
    ) {
        return ChargingSessionResponse.from(sessionService.addEnergy(id, request.energyKwh()));
    }

    @PostMapping("/{id}/stop")
    public BillingRecordResponse stop(@PathVariable Long id, @Valid @RequestBody StopSessionRequest request) {
        return BillingRecordResponse.from(sessionService.stopSession(id, request.energyKwh()));
    }
}
