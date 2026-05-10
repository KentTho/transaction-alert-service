package com.bbo.transactionalert.service.rules;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.enums.TransactionType;
import org.springframework.stereotype.Component;

@Component
public class TransferOutAlertRule implements AlertRule {

    @Override
    public boolean supports(TransactionEvent event) {
        return event.transactionType() == TransactionType.TRANSFER_OUT;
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
                .alertType(AlertType.TRANSFER_OUT_ALERT)
                .severity(Severity.MEDIUM)
                .status(AlertStatus.OPEN)
                .message("Outbound transfer detected for account " + event.accountId())
                .build();
    }
}
