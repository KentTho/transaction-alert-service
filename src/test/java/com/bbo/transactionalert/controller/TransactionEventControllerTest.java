package com.bbo.transactionalert.controller;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.dto.response.EventProcessingResponse;
import com.bbo.transactionalert.enums.ProcessingStatus;
import com.bbo.transactionalert.enums.TransactionType;
import com.bbo.transactionalert.exception.GlobalExceptionHandler;
import com.bbo.transactionalert.service.EventProcessingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TransactionEventControllerTest {

    private EventProcessingService eventProcessingService;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        eventProcessingService = mock(EventProcessingService.class);
        objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new TransactionEventController(eventProcessingService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void postTransactionEvent_validRequest_returnsOk() throws Exception {
        TransactionEvent event = validEvent();
        EventProcessingResponse response = new EventProcessingResponse(
                event.eventId(),
                ProcessingStatus.PROCESSED,
                false,
                "Event processed successfully",
                1,
                List.of(10L)
        );
        when(eventProcessingService.processTransactionEvent(any(TransactionEvent.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/test-events/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(event)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value(event.eventId()))
                .andExpect(jsonPath("$.processingStatus").value("PROCESSED"))
                .andExpect(jsonPath("$.alreadyProcessed").value(false))
                .andExpect(jsonPath("$.alertCount").value(1))
                .andExpect(jsonPath("$.alertIds[0]").value(10));

        verify(eventProcessingService).processTransactionEvent(any(TransactionEvent.class));
    }

    @Test
    void postTransactionEvent_invalidRequest_returnsBadRequest() throws Exception {
        String invalidJson = """
                {
                  "eventId": "",
                  "sourceService": "savings-account-service",
                  "transactionId": 105,
                  "accountId": 12345,
                  "transactionType": "TRANSFER_OUT",
                  "amount": 15000.00,
                  "currency": "USD",
                  "occurredAt": "2026-05-10T16:30:00"
                }
                """;

        mockMvc.perform(post("/api/v1/test-events/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.eventId").exists());

        verify(eventProcessingService, never()).processTransactionEvent(any(TransactionEvent.class));
    }

    @Test
    void postTransactionEvent_invalidEnum_returnsBadRequest() throws Exception {
        String invalidJson = """
                {
                  "eventId": "event-1",
                  "sourceService": "savings-account-service",
                  "transactionId": 105,
                  "accountId": 12345,
                  "transactionType": "TRANSFER",
                  "amount": 15000.00,
                  "currency": "USD",
                  "occurredAt": "2026-05-10T16:30:00"
                }
                """;

        mockMvc.perform(post("/api/v1/test-events/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid request body"));

        verify(eventProcessingService, never()).processTransactionEvent(any(TransactionEvent.class));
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
                LocalDateTime.of(2026, 5, 10, 16, 30),
                "Transfer to another account"
        );
    }
}
