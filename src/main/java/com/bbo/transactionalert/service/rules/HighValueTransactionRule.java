package com.bbo.transactionalert.service.rules;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class HighValueTransactionRule implements AlertRule {

    private static final BigDecimal THRESHOLD = new BigDecimal("5000000.00");

    @Override
    public boolean supports(TransactionEvent event) {
        return event.amount().compareTo(THRESHOLD) >= 0;
    }

    @Override
    public AlertLog evaluate(TransactionEvent event) {
        return AlertLog.builder()
                .eventId(event.eventId())
                .accountId(event.accountId())
                .transactionId(event.transactionId())
                .transactionType(event.transactionType())
                .amount(event.amount())
                .currency(event.currency())
                .alertType(AlertType.HIGH_VALUE_TRANSACTION)
                .severity(Severity.HIGH)
                .status(AlertStatus.OPEN)
                .message("High-value transaction detected for account " + event.accountId())
                .build();
    }
}
