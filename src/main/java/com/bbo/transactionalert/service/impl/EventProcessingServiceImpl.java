package com.bbo.transactionalert.service.impl;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.dto.response.EventProcessingResponse;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.ProcessingStatus;
import com.bbo.transactionalert.repository.AlertLogRepository;
import com.bbo.transactionalert.service.EventProcessingService;
import com.bbo.transactionalert.service.IdempotencyService;
import com.bbo.transactionalert.service.RuleEvaluationService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventProcessingServiceImpl implements EventProcessingService {

    private final IdempotencyService idempotencyService;
    private final RuleEvaluationService ruleEvaluationService;
    private final AlertLogRepository alertLogRepository;

    public EventProcessingServiceImpl(
            IdempotencyService idempotencyService,
            RuleEvaluationService ruleEvaluationService,
            AlertLogRepository alertLogRepository
    ) {
        this.idempotencyService = idempotencyService;
        this.ruleEvaluationService = ruleEvaluationService;
        this.alertLogRepository = alertLogRepository;
    }

    @Override
    @Transactional
    public EventProcessingResponse processTransactionEvent(TransactionEvent event) {
        if (idempotencyService.isProcessed(event.eventId())) {
            return new EventProcessingResponse(
                    event.eventId(),
                    ProcessingStatus.PROCESSED,
                    true,
                    "Event already processed",
                    0,
                    List.of()
            );
        }

        idempotencyService.recordProcessed(event);
        List<AlertLog> alerts = ruleEvaluationService.evaluate(event);
        List<AlertLog> savedAlerts = alertLogRepository.saveAll(alerts);
        List<Long> alertIds = savedAlerts.stream()
                .map(AlertLog::getId)
                .toList();

        return new EventProcessingResponse(
                event.eventId(),
                ProcessingStatus.PROCESSED,
                false,
                "Event processed successfully",
                savedAlerts.size(),
                alertIds
        );
    }
}
