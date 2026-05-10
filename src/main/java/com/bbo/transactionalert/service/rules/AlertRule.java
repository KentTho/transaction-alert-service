package com.bbo.transactionalert.service.rules;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.AlertLog;

public interface AlertRule {

    boolean supports(TransactionEvent event);

    AlertLog evaluate(TransactionEvent event);
}
