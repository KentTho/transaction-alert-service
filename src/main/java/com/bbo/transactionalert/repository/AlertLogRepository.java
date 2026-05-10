package com.bbo.transactionalert.repository;

import com.bbo.transactionalert.entity.AlertLog;
import com.bbo.transactionalert.enums.AlertStatus;
import com.bbo.transactionalert.enums.AlertType;
import com.bbo.transactionalert.enums.Severity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertLogRepository extends JpaRepository<AlertLog, Long> {

    List<AlertLog> findByAccountIdOrderByCreatedAtDesc(Long accountId);

    List<AlertLog> findByStatusOrderByCreatedAtDesc(AlertStatus status);

    List<AlertLog> findBySeverityOrderByCreatedAtDesc(Severity severity);

    List<AlertLog> findByAlertTypeOrderByCreatedAtDesc(AlertType alertType);

    List<AlertLog> findAllByOrderByCreatedAtDesc();
}
