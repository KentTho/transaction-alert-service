package com.bbo.transactionalert.mapper;

import com.bbo.transactionalert.dto.response.AlertResponse;
import com.bbo.transactionalert.entity.AlertLog;
import java.util.List;

public class AlertMapper {

    public AlertResponse toResponse(AlertLog alertLog) {
        if (alertLog == null) {
            return null;
        }

        return new AlertResponse(
                alertLog.getId(),
                alertLog.getEventId(),
                alertLog.getAccountId(),
                alertLog.getTransactionId(),
                alertLog.getTransactionType(),
                alertLog.getAmount(),
                alertLog.getCurrency(),
                alertLog.getAlertType(),
                alertLog.getSeverity(),
                alertLog.getMessage(),
                alertLog.getStatus(),
                alertLog.getCreatedAt(),
                alertLog.getAcknowledgedAt()
        );
    }

    public List<AlertResponse> toResponseList(List<AlertLog> alertLogs) {
        if (alertLogs == null) {
            return List.of();
        }

        return alertLogs.stream()
                .map(this::toResponse)
                .toList();
    }
}
