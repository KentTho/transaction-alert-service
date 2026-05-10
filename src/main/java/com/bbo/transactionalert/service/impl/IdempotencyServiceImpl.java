package com.bbo.transactionalert.service.impl;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.ProcessedEvent;
import com.bbo.transactionalert.enums.ProcessingStatus;
import com.bbo.transactionalert.repository.ProcessedEventRepository;
import com.bbo.transactionalert.service.IdempotencyService;
import org.springframework.stereotype.Service;

@Service
public class IdempotencyServiceImpl implements IdempotencyService {

    static final String TRANSACTION_EVENT_TYPE = "TRANSACTION_EVENT";

    private final ProcessedEventRepository processedEventRepository;

    public IdempotencyServiceImpl(ProcessedEventRepository processedEventRepository) {
        this.processedEventRepository = processedEventRepository;
    }

    @Override
    public boolean isProcessed(String eventId) {
        return processedEventRepository.existsByEventId(eventId);
    }

    @Override
    public ProcessedEvent recordProcessed(TransactionEvent event) {
        ProcessedEvent processedEvent = ProcessedEvent.builder()
                .eventId(event.eventId())
                .sourceService(event.sourceService())
                .eventType(TRANSACTION_EVENT_TYPE)
                .processingStatus(ProcessingStatus.PROCESSED)
                .build();

        return processedEventRepository.save(processedEvent);
    }
}
