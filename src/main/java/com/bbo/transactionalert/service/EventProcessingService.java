package com.bbo.transactionalert.service;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.dto.response.EventProcessingResponse;

public interface EventProcessingService {

    EventProcessingResponse processTransactionEvent(TransactionEvent event);
}
