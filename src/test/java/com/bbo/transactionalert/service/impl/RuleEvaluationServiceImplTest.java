package com.bbo.transactionalert.service.impl;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.enums.TransactionType;
import com.bbo.transactionalert.service.rules.AlertRule;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RuleEvaluationServiceImplTest {

    @Test
    void evaluate_evaluatesMatchingRules() {
        TransactionEvent event = validEvent();
        AlertLog alertLog = alertLog();
        AlertRule matchingRule = mock(AlertRule.class);
        AlertRule nonMatchingRule = mock(AlertRule.class);
        when(matchingRule.supports(event)).thenReturn(true);
        when(matchingRule.evaluate(event)).thenReturn(alertLog);
        when(nonMatchingRule.supports(event)).thenReturn(false);
        RuleEvaluationServiceImpl service = new RuleEvaluationServiceImpl(List.of(matchingRule, nonMatchingRule));

        List<AlertLog> result = service.evaluate(event);

        assertEquals(List.of(alertLog), result);
        verify(matchingRule).evaluate(event);
        verify(nonMatchingRule, never()).evaluate(event);
    }

    @Test
    void evaluate_returnsEmptyListWhenNoRulesMatch() {
        TransactionEvent event = validEvent();
        AlertRule alertRule = mock(AlertRule.class);
        when(alertRule.supports(event)).thenReturn(false);
        RuleEvaluationServiceImpl service = new RuleEvaluationServiceImpl(List.of(alertRule));

        List<AlertLog> result = service.evaluate(event);

        assertEquals(List.of(), result);
        verify(alertRule, never()).evaluate(event);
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

    private static AlertLog alertLog() {
        return AlertLog.builder()
                .eventId("event-1")
                .accountId(12345L)
                .transactionId(105L)
                .transactionType(TransactionType.TRANSFER_OUT)
                .amount(new BigDecimal("15000.00"))
                .currency("USD")
                .alertType(AlertType.TRANSFER_OUT_ALERT)
                .severity(Severity.MEDIUM)
                .status(AlertStatus.OPEN)
                .message("Outbound transfer detected")
                .build();
    }
}
