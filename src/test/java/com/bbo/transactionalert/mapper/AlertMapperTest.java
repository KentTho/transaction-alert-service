package com.bbo.transactionalert.mapper;

import com.bbo.transactionalert.dto.response.AlertResponse;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AlertMapperTest {

    private final AlertMapper alertMapper = new AlertMapper();

    @Test
    void toResponse_mapsImportantFieldsCorrectly() {
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime acknowledgedAt = createdAt.plusMinutes(5);
        AlertLog alertLog = AlertLog.builder()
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
                .status(AlertStatus.ACKNOWLEDGED)
                .createdAt(createdAt)
                .acknowledgedAt(acknowledgedAt)
                .build();

        AlertResponse response = alertMapper.toResponse(alertLog);

        assertEquals(alertLog.getId(), response.id());
        assertEquals(alertLog.getEventId(), response.eventId());
        assertEquals(alertLog.getAccountId(), response.accountId());
        assertEquals(alertLog.getTransactionId(), response.transactionId());
        assertEquals(alertLog.getTransactionType(), response.transactionType());
        assertEquals(alertLog.getAmount(), response.amount());
        assertEquals(alertLog.getCurrency(), response.currency());
        assertEquals(alertLog.getAlertType(), response.alertType());
        assertEquals(alertLog.getSeverity(), response.severity());
        assertEquals(alertLog.getMessage(), response.message());
        assertEquals(alertLog.getStatus(), response.status());
        assertEquals(alertLog.getCreatedAt(), response.createdAt());
        assertEquals(alertLog.getAcknowledgedAt(), response.acknowledgedAt());
    }
}
