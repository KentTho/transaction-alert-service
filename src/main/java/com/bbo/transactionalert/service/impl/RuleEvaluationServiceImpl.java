package com.bbo.transactionalert.service.impl;

import com.bbo.transactionalert.dto.event.TransactionEvent;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.service.RuleEvaluationService;
import com.bbo.transactionalert.service.rules.AlertRule;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RuleEvaluationServiceImpl implements RuleEvaluationService {

    private final List<AlertRule> alertRules;

    public RuleEvaluationServiceImpl(List<AlertRule> alertRules) {
        this.alertRules = alertRules;
    }

    @Override
    public List<AlertLog> evaluate(TransactionEvent event) {
        return alertRules.stream()
                .filter(rule -> rule.supports(event))
                .map(rule -> rule.evaluate(event))
                .toList();
    }
}
