package com.nexuscore.application.usecase;

import com.nexuscore.application.query.EventLogQuery;
import com.nexuscore.domain.model.EventLog;
import com.nexuscore.domain.port.EventLogRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Application Use Case — Query side for EventLogs.
 */
@Service
@RequiredArgsConstructor
public class EventLogQueryUseCase {

    private final EventLogRepositoryPort eventLogRepository;

    @Transactional(readOnly = true)
    public List<EventLog> handle(EventLogQuery query) {
        return switch (query) {
            case EventLogQuery.FindAll q -> eventLogRepository.findAll();
            case EventLogQuery.FindRecent q -> eventLogRepository.findRecent(q.limit());
            case EventLogQuery.FindByEventType q -> eventLogRepository.findByEventType(q.eventType());
            case EventLogQuery.FindBySourceApp q -> eventLogRepository.findBySourceApp(q.sourceApp());
        };
    }
}
