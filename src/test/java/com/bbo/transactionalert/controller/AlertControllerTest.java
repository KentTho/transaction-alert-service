package com.bbo.transactionalert.controller;

import com.bbo.transactionalert.dto.response.AcknowledgeAlertResponse;
import com.bbo.transactionalert.dto.response.AlertListResponse;
import com.bbo.transactionalert.dto.response.AlertResponse;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.enums.TransactionType;
import com.bbo.transactionalert.exception.AlertAlreadyAcknowledgedException;
import com.bbo.transactionalert.exception.AlertNotFoundException;
import com.bbo.transactionalert.exception.GlobalExceptionHandler;
import com.bbo.transactionalert.service.AlertService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AlertControllerTest {

    private AlertService alertService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        alertService = mock(AlertService.class);

        mockMvc = MockMvcBuilders.standaloneSetup(new AlertController(alertService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getAlerts_returnsOk() throws Exception {
        AlertListResponse response = new AlertListResponse(List.of(alertResponse()), 1);
        when(alertService.getAlerts(AlertStatus.OPEN, Severity.HIGH, AlertType.HIGH_VALUE_TRANSACTION, 12345L))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/alerts")
                        .param("status", "OPEN")
                        .param("severity", "HIGH")
                        .param("alertType", "HIGH_VALUE_TRANSACTION")
                        .param("accountId", "12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.alerts[0].id").value(10));

        verify(alertService).getAlerts(AlertStatus.OPEN, Severity.HIGH, AlertType.HIGH_VALUE_TRANSACTION, 12345L);
    }

    @Test
    void getAlerts_invalidStatusQueryParam_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/alerts")
                        .param("status", "INVALID_STATUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid request parameter"))
                .andExpect(jsonPath("$.validationErrors.status").value("Invalid value: INVALID_STATUS"));

        verifyNoInteractions(alertService);
    }

    @Test
    void getAlertById_returnsOk() throws Exception {
        AlertResponse response = alertResponse();
        when(alertService.getAlertById(10L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/alerts/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.eventId").value("event-1"))
                .andExpect(jsonPath("$.alertType").value("HIGH_VALUE_TRANSACTION"));

        verify(alertService).getAlertById(10L);
    }

    @Test
    void getAlertById_invalidPathVariable_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/alerts/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid request parameter"))
                .andExpect(jsonPath("$.validationErrors.id").value("Invalid value: abc"));

        verifyNoInteractions(alertService);
    }

    @Test
    void getAlertById_notFound_returnsNotFound() throws Exception {
        when(alertService.getAlertById(10L)).thenThrow(new AlertNotFoundException(10L));

        mockMvc.perform(get("/api/v1/alerts/{id}", 10L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Alert not found with id: 10"));

        verify(alertService).getAlertById(10L);
    }

    @Test
    void getAlertsByAccountId_returnsOk() throws Exception {
        AlertListResponse response = new AlertListResponse(List.of(alertResponse()), 1);
        when(alertService.getAlertsByAccountId(12345L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/alerts/accounts/{accountId}", 12345L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.alerts[0].accountId").value(12345));

        verify(alertService).getAlertsByAccountId(12345L);
    }

    @Test
    void acknowledgeAlert_returnsOk() throws Exception {
        LocalDateTime acknowledgedAt = LocalDateTime.of(2026, 5, 10, 16, 45);
        AcknowledgeAlertResponse response = new AcknowledgeAlertResponse(
                10L,
                AlertStatus.ACKNOWLEDGED,
                acknowledgedAt,
                "Alert acknowledged successfully"
        );
        when(alertService.acknowledgeAlert(10L)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/alerts/{id}/acknowledge", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertId").value(10))
                .andExpect(jsonPath("$.status").value("ACKNOWLEDGED"))
                .andExpect(jsonPath("$.message").value("Alert acknowledged successfully"));

        verify(alertService).acknowledgeAlert(10L);
    }

    @Test
    void acknowledgeAlert_alreadyAcknowledged_returnsConflict() throws Exception {
        when(alertService.acknowledgeAlert(10L)).thenThrow(new AlertAlreadyAcknowledgedException(10L));

        mockMvc.perform(patch("/api/v1/alerts/{id}/acknowledge", 10L))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Alert already acknowledged with id: 10"));

        verify(alertService).acknowledgeAlert(10L);
    }

    private static AlertResponse alertResponse() {
        return new AlertResponse(
                10L,
                "event-1",
                12345L,
                105L,
                TransactionType.TRANSFER_OUT,
                new BigDecimal("6000000.00"),
                "USD",
                AlertType.HIGH_VALUE_TRANSACTION,
                Severity.HIGH,
                "High-value transaction detected",
                AlertStatus.OPEN,
                LocalDateTime.of(2026, 5, 10, 16, 30),
                null
        );
    }
}
