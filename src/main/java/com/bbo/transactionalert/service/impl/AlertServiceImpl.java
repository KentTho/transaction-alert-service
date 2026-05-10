package com.bbo.transactionalert.service.impl;

import com.bbo.transactionalert.dto.response.AcknowledgeAlertResponse;
import com.bbo.transactionalert.dto.response.AlertListResponse;
import com.bbo.transactionalert.dto.response.AlertResponse;
import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import com.bbo.transactionalert.exception.AlertAlreadyAcknowledgedException;
import com.bbo.transactionalert.exception.AlertNotFoundException;
import com.bbo.transactionalert.mapper.AlertMapper;
import com.bbo.transactionalert.repository.AlertLogRepository;
import com.bbo.transactionalert.service.AlertService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AlertServiceImpl implements AlertService {

    private final AlertLogRepository alertLogRepository;
    private final AlertMapper alertMapper = new AlertMapper();

    public AlertServiceImpl(AlertLogRepository alertLogRepository) {
        this.alertLogRepository = alertLogRepository;
    }

    @Override
    public AlertResponse getAlertById(Long id) {
        AlertLog alertLog = findAlertOrThrow(id);
        return alertMapper.toResponse(alertLog);
    }

    @Override
    public AlertListResponse getAlerts(AlertStatus status, Severity severity, AlertType alertType, Long accountId) {
        List<AlertLog> alertLogs;
        if (accountId != null) {
            alertLogs = alertLogRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
        } else if (status != null) {
            alertLogs = alertLogRepository.findByStatusOrderByCreatedAtDesc(status);
        } else if (severity != null) {
            alertLogs = alertLogRepository.findBySeverityOrderByCreatedAtDesc(severity);
        } else if (alertType != null) {
            alertLogs = alertLogRepository.findByAlertTypeOrderByCreatedAtDesc(alertType);
        } else {
            alertLogs = alertLogRepository.findAllByOrderByCreatedAtDesc();
        }

        return toListResponse(alertLogs);
    }

    @Override
    public AlertListResponse getAlertsByAccountId(Long accountId) {
        List<AlertLog> alertLogs = alertLogRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
        return toListResponse(alertLogs);
    }

    @Override
    public AcknowledgeAlertResponse acknowledgeAlert(Long id) {
        AlertLog alertLog = findAlertOrThrow(id);
        if (alertLog.getStatus() == AlertStatus.ACKNOWLEDGED) {
            throw new AlertAlreadyAcknowledgedException(id);
        }

        LocalDateTime acknowledgedAt = LocalDateTime.now();
        alertLog.setStatus(AlertStatus.ACKNOWLEDGED);
        alertLog.setAcknowledgedAt(acknowledgedAt);
        AlertLog savedAlert = alertLogRepository.save(alertLog);

        return new AcknowledgeAlertResponse(
                savedAlert.getId(),
                savedAlert.getStatus(),
                savedAlert.getAcknowledgedAt(),
                "Alert acknowledged successfully"
        );
    }

    private AlertLog findAlertOrThrow(Long id) {
        return alertLogRepository.findById(id)
                .orElseThrow(() -> new AlertNotFoundException(id));
    }

    private AlertListResponse toListResponse(List<AlertLog> alertLogs) {
        List<AlertResponse> alertResponses = alertMapper.toResponseList(alertLogs);
        return new AlertListResponse(alertResponses, alertResponses.size());
    }
}
