package com.evcharging.network.billing;

import com.evcharging.network.dto.BillingRecordResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @GetMapping
    public List<BillingRecordResponse> listBillingRecords() {
        return billingService.findAll().stream().map(BillingRecordResponse::from).toList();
    }

    @GetMapping("/session/{sessionId}")
    public BillingRecordResponse getBySession(@PathVariable Long sessionId) {
        return BillingRecordResponse.from(billingService.findBySessionId(sessionId));
    }
}
