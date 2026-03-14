package com.nexuscore.infrastructure.persistence.adapter;

import com.nexuscore.infrastructure.persistence.entity.RuleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository — infrastructure only.
 * Never referenced by domain or application layers.
 */
@Repository
public interface RuleJpaRepository extends JpaRepository<RuleJpaEntity, UUID> {

    List<RuleJpaEntity> findByEventType(String eventType);

    List<RuleJpaEntity> findByEventTypeAndEnabled(String eventType, boolean enabled);

    List<RuleJpaEntity> findByEnabledOrderByPriorityAsc(boolean enabled);
}
