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

class HighValueTransactionRuleTest {

    private final HighValueTransactionRule rule = new HighValueTransactionRule();

    @Test
    void supports_returnsTrueWhenAmountIsAtLeastThreshold() {
        TransactionEvent event = eventWithAmount(new BigDecimal("5000000.00"));

        assertTrue(rule.supports(event));
    }

    @Test
    void supports_returnsFalseWhenAmountIsBelowThreshold() {
        TransactionEvent event = eventWithAmount(new BigDecimal("4999999.99"));

        assertFalse(rule.supports(event));
    }

    @Test
    void evaluate_createsHighValueTransactionAlertWithHighSeverity() {
        TransactionEvent event = eventWithAmount(new BigDecimal("6000000.00"));

        AlertLog alertLog = rule.evaluate(event);

        assertEquals(event.eventId(), alertLog.getEventId());
        assertEquals(event.accountId(), alertLog.getAccountId());
        assertEquals(event.transactionId(), alertLog.getTransactionId());
        assertEquals(event.transactionType(), alertLog.getTransactionType());
        assertEquals(event.amount(), alertLog.getAmount());
        assertEquals(event.currency(), alertLog.getCurrency());
        assertEquals(AlertType.HIGH_VALUE_TRANSACTION, alertLog.getAlertType());
        assertEquals(Severity.HIGH, alertLog.getSeverity());
        assertEquals(AlertStatus.OPEN, alertLog.getStatus());
    }

    private static TransactionEvent eventWithAmount(BigDecimal amount) {
        return new TransactionEvent(
                "event-1",
                "savings-account-service",
                105L,
                12345L,
                67890L,
                TransactionType.TRANSFER_OUT,
                amount,
                "USD",
                LocalDateTime.now(),
                "Transfer to another account"
        );
    }
}
