package com.bbo.transactionalert.dto.event;

import com.bbo.transactionalert.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionEvent(
        @NotBlank String eventId,
        @NotBlank String sourceService,
        @NotNull Long transactionId,
        @NotNull Long accountId,
        Long relatedAccountId,
        @NotNull TransactionType transactionType,
        @NotNull @Positive BigDecimal amount,
        @NotBlank String currency,
        @NotNull LocalDateTime occurredAt,
        String description
) {
}
