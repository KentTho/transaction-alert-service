package com.bbo.transactionalert.dto.response;

import com.bbo.transactionalert.enums.AlertStatus;
import java.time.LocalDateTime;

public record AcknowledgeAlertResponse(
        Long alertId,
        AlertStatus status,
        LocalDateTime acknowledgedAt,
        String message
) {
}
