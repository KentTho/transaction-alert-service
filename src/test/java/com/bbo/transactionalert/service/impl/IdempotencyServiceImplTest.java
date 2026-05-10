package com.bbo.transactionalert.service.impl;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.ProcessedEvent;
import com.bbo.transactionalert.enums.ProcessingStatus;
import com.bbo.transactionalert.enums.TransactionType;
import com.bbo.transactionalert.repository.ProcessedEventRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdempotencyServiceImplTest {

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @InjectMocks
    private IdempotencyServiceImpl idempotencyService;

    @Test
    void isProcessed_delegatesToRepository() {
        when(processedEventRepository.existsByEventId("event-1")).thenReturn(true);

        boolean processed = idempotencyService.isProcessed("event-1");

        assertEquals(true, processed);
        verify(processedEventRepository).existsByEventId("event-1");
    }

    @Test
    void recordProcessed_savesProcessedEventWithCorrectFields() {
        TransactionEvent event = validEvent();
        when(processedEventRepository.save(any(ProcessedEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        idempotencyService.recordProcessed(event);

        ArgumentCaptor<ProcessedEvent> captor = ArgumentCaptor.forClass(ProcessedEvent.class);
        verify(processedEventRepository).save(captor.capture());
        ProcessedEvent saved = captor.getValue();
        assertEquals(event.eventId(), saved.getEventId());
        assertEquals(event.sourceService(), saved.getSourceService());
        assertEquals("TRANSACTION_EVENT", saved.getEventType());
        assertEquals(ProcessingStatus.PROCESSED, saved.getProcessingStatus());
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
}
