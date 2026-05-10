package com.bbo.transactionalert.service;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.ProcessedEvent;

public interface IdempotencyService {

    boolean isProcessed(String eventId);

    ProcessedEvent recordProcessed(TransactionEvent event);
}
