package com.bbo.transactionalert.controller;

import com.bbo.transactionalert.dto.response.AcknowledgeAlertResponse;
import com.bbo.transactionalert.dto.response.AlertListResponse;
import com.bbo.transactionalert.dto.response.AlertResponse;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<AlertListResponse> getAlerts(
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) AlertType alertType,
            @RequestParam(required = false) Long accountId
    ) {
        return ResponseEntity.ok(alertService.getAlerts(status, severity, alertType, accountId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertResponse> getAlertById(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.getAlertById(id));
    }

    @GetMapping("/accounts/{accountId}")
    public ResponseEntity<AlertListResponse> getAlertsByAccountId(@PathVariable Long accountId) {
        return ResponseEntity.ok(alertService.getAlertsByAccountId(accountId));
    }

    @PatchMapping("/{id}/acknowledge")
    public ResponseEntity<AcknowledgeAlertResponse> acknowledgeAlert(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.acknowledgeAlert(id));
    }
}
