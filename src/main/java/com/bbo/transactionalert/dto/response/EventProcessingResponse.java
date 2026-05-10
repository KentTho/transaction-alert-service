package com.bbo.transactionalert.dto.response;

import com.bbo.transactionalert.enums.ProcessingStatus;
import java.util.List;

public record EventProcessingResponse(
        String eventId,
        ProcessingStatus processingStatus,
        boolean alreadyProcessed,
        String message,
        int alertCount,
        List<Long> alertIds
) {
}
