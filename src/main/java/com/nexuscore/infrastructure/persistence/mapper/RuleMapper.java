package com.nexuscore.infrastructure.persistence.mapper;

import com.nexuscore.domain.model.Rule;
import com.nexuscore.infrastructure.persistence.entity.RuleJpaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper between domain Rule and JPA RuleJpaEntity.
 * Spring component model — auto-injected everywhere.
 */
@Mapper(componentModel = "spring")
public interface RuleMapper {

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    RuleJpaEntity toEntity(Rule rule);

    Rule toDomain(RuleJpaEntity entity);
}
