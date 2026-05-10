package com.bbo.transactionalert.dto.event;

import com.bbo.transactionalert.enums.TransactionType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionEventValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void validTransactionEvent_hasNoValidationErrors() {
        TransactionEvent event = validEvent();

        Set<ConstraintViolation<TransactionEvent>> violations = validator.validate(event);

        assertTrue(violations.isEmpty());
    }

    @Test
    void blankEventId_hasValidationError() {
        TransactionEvent event = new TransactionEvent(
                "",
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

        Set<ConstraintViolation<TransactionEvent>> violations = validator.validate(event);

        assertTrue(hasViolationFor(violations, "eventId"));
    }

    @Test
    void negativeAmount_hasValidationError() {
        TransactionEvent event = new TransactionEvent(
                "a1b2c3d4-e5f6-7890-1234-567890abcdef",
                "savings-account-service",
                105L,
                12345L,
                67890L,
                TransactionType.TRANSFER_OUT,
                new BigDecimal("-1.00"),
                "USD",
                LocalDateTime.now(),
                "Transfer to another account"
        );

        Set<ConstraintViolation<TransactionEvent>> violations = validator.validate(event);

        assertTrue(hasViolationFor(violations, "amount"));
    }

    @Test
    void missingTransactionType_hasValidationError() {
        TransactionEvent event = new TransactionEvent(
                "a1b2c3d4-e5f6-7890-1234-567890abcdef",
                "savings-account-service",
                105L,
                12345L,
                67890L,
                null,
                new BigDecimal("15000.00"),
                "USD",
                LocalDateTime.now(),
                "Transfer to another account"
        );

        Set<ConstraintViolation<TransactionEvent>> violations = validator.validate(event);

        assertTrue(hasViolationFor(violations, "transactionType"));
    }

    private static TransactionEvent validEvent() {
        return new TransactionEvent(
                "a1b2c3d4-e5f6-7890-1234-567890abcdef",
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

    private static boolean hasViolationFor(
            Set<ConstraintViolation<TransactionEvent>> violations,
            String propertyName
    ) {
        return violations.stream()
                .anyMatch(violation -> propertyName.equals(violation.getPropertyPath().toString()));
    }
}
