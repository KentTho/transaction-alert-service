package com.bbo.transactionalert.service;

import com.bbo.transactionalert.dto.response.AcknowledgeAlertResponse;
import com.bbo.transactionalert.dto.response.AlertListResponse;
import com.bbo.transactionalert.dto.response.AlertResponse;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;

public interface AlertService {

    AlertResponse getAlertById(Long id);

    AlertListResponse getAlerts(AlertStatus status, Severity severity, AlertType alertType, Long accountId);

    AlertListResponse getAlertsByAccountId(Long accountId);

    AcknowledgeAlertResponse acknowledgeAlert(Long id);
}
