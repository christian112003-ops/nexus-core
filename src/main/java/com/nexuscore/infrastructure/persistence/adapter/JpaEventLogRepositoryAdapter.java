package com.nexuscore.infrastructure.persistence.adapter;

import com.nexuscore.domain.model.EventLog;
import com.nexuscore.domain.port.EventLogRepositoryPort;
import com.nexuscore.infrastructure.persistence.mapper.EventLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Infrastructure adapter for EventLog persistence.
 */
@Component
@RequiredArgsConstructor
public class JpaEventLogRepositoryAdapter implements EventLogRepositoryPort {

    private final EventLogJpaRepository jpaRepository;
    private final EventLogMapper mapper;

    @Override
    public EventLog save(EventLog eventLog) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(eventLog)));
    }

    @Override
    public List<EventLog> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<EventLog> findByEventType(String eventType) {
        return jpaRepository.findByEventType(eventType).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<EventLog> findBySourceApp(String sourceApp) {
        return jpaRepository.findBySourceApp(sourceApp).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<EventLog> findRecent(int limit) {
        return jpaRepository.findRecent(PageRequest.of(0, limit))
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public long countByStatus(EventLog.ProcessingStatus status) {
        return jpaRepository.countByStatus(status);
    }
}
