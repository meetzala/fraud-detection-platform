package com.meetzala.fraud.controller;

import com.meetzala.fraud.model.Transaction;
import com.meetzala.fraud.service.EnrichmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/enrich")
public class EnrichmentController {

    private final EnrichmentService enrichmentService;

    public EnrichmentController(EnrichmentService enrichmentService) {
        this.enrichmentService = enrichmentService;
    }

    @PostMapping
    public ResponseEntity<Transaction> enrich(@Valid @RequestBody Transaction transaction) {
        enrichmentService.process(transaction);
        return ResponseEntity.ok(transaction);
    }
}