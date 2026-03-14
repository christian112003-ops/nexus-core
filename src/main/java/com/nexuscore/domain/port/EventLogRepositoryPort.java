package com.nexuscore.domain.port;

import com.nexuscore.domain.model.EventLog;

import java.util.List;
import java.util.UUID;

/**
 * Output port for persisting and retrieving event logs.
 */
public interface EventLogRepositoryPort {

    EventLog save(EventLog eventLog);

    List<EventLog> findAll();

    List<EventLog> findByEventType(String eventType);

    List<EventLog> findBySourceApp(String sourceApp);

    List<EventLog> findRecent(int limit);

    long countByStatus(EventLog.ProcessingStatus status);
}
