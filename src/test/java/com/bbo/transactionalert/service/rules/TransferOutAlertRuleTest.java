package com.bbo.transactionalert.service.rules;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferOutAlertRuleTest {

    private final TransferOutAlertRule rule = new TransferOutAlertRule();

    @Test
    void supports_returnsTrueForTransferOut() {
        TransactionEvent event = eventWithType(TransactionType.TRANSFER_OUT);

        assertTrue(rule.supports(event));
    }

    @Test
    void supports_returnsFalseForTransferIn() {
        TransactionEvent event = eventWithType(TransactionType.TRANSFER_IN);

        assertFalse(rule.supports(event));
    }

    @Test
    void evaluate_createsTransferOutAlert() {
        TransactionEvent event = eventWithType(TransactionType.TRANSFER_OUT);

        AlertLog alertLog = rule.evaluate(event);

        assertEquals(event.eventId(), alertLog.getEventId());
        assertEquals(event.accountId(), alertLog.getAccountId());
        assertEquals(AlertType.TRANSFER_OUT_ALERT, alertLog.getAlertType());
        assertEquals(Severity.MEDIUM, alertLog.getSeverity());
        assertEquals(AlertStatus.OPEN, alertLog.getStatus());
    }

    private static TransactionEvent eventWithType(TransactionType transactionType) {
        return new TransactionEvent(
                "event-1",
                "savings-account-service",
                105L,
                12345L,
                67890L,
                transactionType,
                new BigDecimal("2500.00"),
                "USD",
                LocalDateTime.now(),
                "Transfer"
        );
    }
}
