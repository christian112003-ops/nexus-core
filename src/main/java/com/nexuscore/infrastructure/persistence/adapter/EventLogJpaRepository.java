package com.nexuscore.infrastructure.persistence.adapter;

import com.nexuscore.infrastructure.persistence.entity.EventLogJpaEntity;
import com.nexuscore.domain.model.EventLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for EventLog entities.
 */
@Repository
public interface EventLogJpaRepository extends JpaRepository<EventLogJpaEntity, UUID> {

    List<EventLogJpaEntity> findByEventType(String eventType);

    List<EventLogJpaEntity> findBySourceApp(String sourceApp);

    List<EventLogJpaEntity> findByStatus(EventLog.ProcessingStatus status);

    long countByStatus(EventLog.ProcessingStatus status);

    @Query("SELECT e FROM EventLogJpaEntity e ORDER BY e.processedAt DESC")
    List<EventLogJpaEntity> findRecent(Pageable pageable);
}
