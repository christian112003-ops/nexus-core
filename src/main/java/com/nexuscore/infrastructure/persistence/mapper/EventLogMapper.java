package com.nexuscore.infrastructure.persistence.mapper;

import com.nexuscore.domain.model.EventLog;
import com.nexuscore.infrastructure.persistence.entity.EventLogJpaEntity;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper between domain EventLog and JPA EventLogJpaEntity.
 */
@Mapper(componentModel = "spring")
public interface EventLogMapper {

    EventLogJpaEntity toEntity(EventLog eventLog);

    EventLog toDomain(EventLogJpaEntity entity);
}
