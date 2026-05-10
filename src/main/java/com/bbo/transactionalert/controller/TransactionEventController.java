package com.bbo.transactionalert.controller;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.dto.response.EventProcessingResponse;
import com.bbo.transactionalert.service.EventProcessingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test-events")
public class TransactionEventController {

    private final EventProcessingService eventProcessingService;

    public TransactionEventController(EventProcessingService eventProcessingService) {
        this.eventProcessingService = eventProcessingService;
    }

    @PostMapping("/transactions")
    public ResponseEntity<EventProcessingResponse> processTransactionEvent(
            @Valid @RequestBody TransactionEvent event
    ) {
        return ResponseEntity.ok(eventProcessingService.processTransactionEvent(event));
    }
}
