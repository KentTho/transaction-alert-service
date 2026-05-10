package com.bbo.transactionalert.service.impl;

import com.bbo.transactionalert.dto.response.AcknowledgeAlertResponse;
import com.bbo.transactionalert.dto.response.AlertResponse;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.enums.TransactionType;
import com.bbo.transactionalert.exception.AlertAlreadyAcknowledgedException;
import com.bbo.transactionalert.exception.AlertNotFoundException;
import com.bbo.transactionalert.repository.AlertLogRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertServiceImplTest {

    @Mock
    private AlertLogRepository alertLogRepository;

    @InjectMocks
    private AlertServiceImpl alertService;

    @Test
    void getAlertById_returnsMappedAlert() {
        AlertLog alertLog = alertLog(AlertStatus.OPEN);
        when(alertLogRepository.findById(10L)).thenReturn(Optional.of(alertLog));

        AlertResponse response = alertService.getAlertById(10L);

        assertEquals(alertLog.getId(), response.id());
        assertEquals(alertLog.getEventId(), response.eventId());
        assertEquals(alertLog.getAlertType(), response.alertType());
        assertEquals(alertLog.getSeverity(), response.severity());
    }

    @Test
    void getAlertById_throwsAlertNotFoundException() {
        when(alertLogRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(AlertNotFoundException.class, () -> alertService.getAlertById(10L));
    }

    @Test
    void acknowledgeAlert_changesStatusToAcknowledged() {
        AlertLog alertLog = alertLog(AlertStatus.OPEN);
        when(alertLogRepository.findById(10L)).thenReturn(Optional.of(alertLog));
        when(alertLogRepository.save(any(AlertLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AcknowledgeAlertResponse response = alertService.acknowledgeAlert(10L);

        assertEquals(AlertStatus.ACKNOWLEDGED, alertLog.getStatus());
        assertNotNull(alertLog.getAcknowledgedAt());
        assertEquals(10L, response.alertId());
        assertEquals(AlertStatus.ACKNOWLEDGED, response.status());
        assertNotNull(response.acknowledgedAt());
        verify(alertLogRepository).save(alertLog);
    }

    @Test
    void acknowledgeAlert_throwsAlertAlreadyAcknowledgedExceptionIfAlreadyAcknowledged() {
        AlertLog alertLog = alertLog(AlertStatus.ACKNOWLEDGED);
        when(alertLogRepository.findById(10L)).thenReturn(Optional.of(alertLog));

        assertThrows(AlertAlreadyAcknowledgedException.class, () -> alertService.acknowledgeAlert(10L));
        verify(alertLogRepository, never()).save(any(AlertLog.class));
    }

    private static AlertLog alertLog(AlertStatus status) {
        return AlertLog.builder()
                .id(10L)
                .eventId("event-1")
                .accountId(12345L)
                .transactionId(105L)
                .transactionType(TransactionType.WITHDRAWAL)
                .amount(new BigDecimal("2500.00"))
                .currency("USD")
                .alertType(AlertType.WITHDRAWAL_ALERT)
                .severity(Severity.MEDIUM)
                .message("Withdrawal alert")
                .status(status)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
