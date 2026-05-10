package com.bbo.transactionalert.dto.response;

import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AlertResponse(
        Long id,
        String eventId,
        Long accountId,
        Long transactionId,
        TransactionType transactionType,
        BigDecimal amount,
        String currency,
        AlertType alertType,
        Severity severity,
        String message,
        AlertStatus status,
        LocalDateTime createdAt,
        LocalDateTime acknowledgedAt
) {
}
