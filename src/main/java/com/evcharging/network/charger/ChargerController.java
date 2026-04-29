package com.evcharging.network.charger;

import com.evcharging.network.dto.ChargerResponse;
import com.evcharging.network.dto.CreateChargerRequest;
import com.evcharging.network.dto.UpdateChargerStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chargers")
public class ChargerController {

    private final ChargerService chargerService;

    public ChargerController(ChargerService chargerService) {
        this.chargerService = chargerService;
    }

    @GetMapping
    public List<ChargerResponse> listChargers() {
        return chargerService.findAll().stream().map(ChargerResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChargerResponse createCharger(@Valid @RequestBody CreateChargerRequest request) {
        return ChargerResponse.from(chargerService.create(request));
    }

    @GetMapping("/{id}")
    public ChargerResponse getCharger(@PathVariable Long id) {
        return ChargerResponse.from(chargerService.findById(id));
    }

    @PatchMapping("/{id}/status")
    public ChargerResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateChargerStatusRequest request
    ) {
        return ChargerResponse.from(chargerService.updateStatus(id, request.status()));
    }
}
