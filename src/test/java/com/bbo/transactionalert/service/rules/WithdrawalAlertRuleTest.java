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

class WithdrawalAlertRuleTest {

    private final WithdrawalAlertRule rule = new WithdrawalAlertRule();

    @Test
    void supports_returnsTrueForWithdrawal() {
        TransactionEvent event = eventWithType(TransactionType.WITHDRAWAL);

        assertTrue(rule.supports(event));
    }

    @Test
    void supports_returnsFalseForDeposit() {
        TransactionEvent event = eventWithType(TransactionType.DEPOSIT);

        assertFalse(rule.supports(event));
    }

    @Test
    void evaluate_createsWithdrawalAlert() {
        TransactionEvent event = eventWithType(TransactionType.WITHDRAWAL);

        AlertLog alertLog = rule.evaluate(event);

        assertEquals(event.eventId(), alertLog.getEventId());
        assertEquals(event.accountId(), alertLog.getAccountId());
        assertEquals(AlertType.WITHDRAWAL_ALERT, alertLog.getAlertType());
        assertEquals(Severity.MEDIUM, alertLog.getSeverity());
        assertEquals(AlertStatus.OPEN, alertLog.getStatus());
    }

    private static TransactionEvent eventWithType(TransactionType transactionType) {
        return new TransactionEvent(
                "event-1",
                "savings-account-service",
                105L,
                12345L,
                null,
                transactionType,
                new BigDecimal("2500.00"),
                "USD",
                LocalDateTime.now(),
                null
        );
    }
}
