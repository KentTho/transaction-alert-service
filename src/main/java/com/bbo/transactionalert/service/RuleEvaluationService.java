package com.bbo.transactionalert.service;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.AlertLog;
import java.util.List;

public interface RuleEvaluationService {

    List<AlertLog> evaluate(TransactionEvent event);
}
