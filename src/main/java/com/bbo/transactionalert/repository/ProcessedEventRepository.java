package com.bbo.transactionalert.repository;

import com.bbo.transactionalert.entity.ProcessedEvent;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, Long> {

    boolean existsByEventId(String eventId);

    Optional<ProcessedEvent> findByEventId(String eventId);
}
