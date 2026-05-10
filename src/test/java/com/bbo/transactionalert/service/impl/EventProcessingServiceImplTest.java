package com.bbo.transactionalert.service.impl;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.dto.response.EventProcessingResponse;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.ProcessingStatus;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.enums.TransactionType;
import com.bbo.transactionalert.repository.AlertLogRepository;
import com.bbo.transactionalert.service.IdempotencyService;
import com.bbo.transactionalert.service.RuleEvaluationService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventProcessingServiceImplTest {

    @Mock
    private IdempotencyService idempotencyService;

    @Mock
    private RuleEvaluationService ruleEvaluationService;

    @Mock
    private AlertLogRepository alertLogRepository;

    @InjectMocks
    private EventProcessingServiceImpl eventProcessingService;

    @Test
    void duplicateEvent_returnsAlreadyProcessedTrueAndDoesNotSaveAlerts() {
        TransactionEvent event = validEvent();
        when(idempotencyService.isProcessed(event.eventId())).thenReturn(true);

        EventProcessingResponse response = eventProcessingService.processTransactionEvent(event);

        assertEquals(event.eventId(), response.eventId());
        assertEquals(ProcessingStatus.PROCESSED, response.processingStatus());
        assertTrue(response.alreadyProcessed());
        assertEquals(0, response.alertCount());
        assertEquals(List.of(), response.alertIds());
        verify(idempotencyService, never()).recordProcessed(event);
        verify(ruleEvaluationService, never()).evaluate(event);
        verify(alertLogRepository, never()).saveAll(anyList());
    }

    @Test
    void newEvent_recordsProcessedEventEvaluatesRulesSavesAlertsAndReturnsAlertIds() {
        TransactionEvent event = validEvent();
        AlertLog alertDraft = alertLog(null);
        AlertLog savedAlert = alertLog(20L);
        List<AlertLog> alertDrafts = List.of(alertDraft);
        List<AlertLog> savedAlerts = List.of(savedAlert);
        when(idempotencyService.isProcessed(event.eventId())).thenReturn(false);
        when(ruleEvaluationService.evaluate(event)).thenReturn(alertDrafts);
        when(alertLogRepository.saveAll(alertDrafts)).thenReturn(savedAlerts);

        EventProcessingResponse response = eventProcessingService.processTransactionEvent(event);

        assertEquals(event.eventId(), response.eventId());
        assertEquals(ProcessingStatus.PROCESSED, response.processingStatus());
        assertEquals(false, response.alreadyProcessed());
        assertEquals(1, response.alertCount());
        assertEquals(List.of(20L), response.alertIds());
        verify(idempotencyService).recordProcessed(event);
        verify(ruleEvaluationService).evaluate(event);
        verify(alertLogRepository).saveAll(alertDrafts);
    }

    @Test
    void eventWithNoMatchingRules_returnsAlertCountZero() {
        TransactionEvent event = validEvent();
        when(idempotencyService.isProcessed(event.eventId())).thenReturn(false);
        when(ruleEvaluationService.evaluate(event)).thenReturn(List.of());
        when(alertLogRepository.saveAll(List.of())).thenReturn(List.of());

        EventProcessingResponse response = eventProcessingService.processTransactionEvent(event);

        assertEquals(0, response.alertCount());
        assertEquals(List.of(), response.alertIds());
        verify(idempotencyService).recordProcessed(event);
        verify(alertLogRepository).saveAll(List.of());
    }

    private static TransactionEvent validEvent() {
        return new TransactionEvent(
                "event-1",
                "savings-account-service",
                105L,
                12345L,
                67890L,
                TransactionType.TRANSFER_OUT,
                new BigDecimal("15000.00"),
                "USD",
                LocalDateTime.now(),
                "Transfer to another account"
        );
    }

    private static AlertLog alertLog(Long id) {
        return AlertLog.builder()
                .id(id)
                .eventId("event-1")
                .accountId(12345L)
                .transactionId(105L)
                .transactionType(TransactionType.TRANSFER_OUT)
                .amount(new BigDecimal("15000.00"))
                .currency("USD")
                .alertType(AlertType.TRANSFER_OUT_ALERT)
                .severity(Severity.MEDIUM)
                .message("Outbound transfer detected")
                .status(AlertStatus.OPEN)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
