package com.nexuscore.infrastructure.persistence.adapter;

import com.nexuscore.domain.model.Rule;
import com.nexuscore.domain.port.RuleRepositoryPort;
import com.nexuscore.infrastructure.persistence.mapper.RuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Infrastructure adapter — implements the domain port using JPA.
 * This is the Hexagonal Architecture "secondary adapter".
 *
 * If tomorrow you switch to MongoDB, only THIS class changes.
 */
@Component
@RequiredArgsConstructor
public class JpaRuleRepositoryAdapter implements RuleRepositoryPort {

    private final RuleJpaRepository jpaRepository;
    private final RuleMapper mapper;

    @Override
    public Rule save(Rule rule) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(rule)));
    }

    @Override
    public Optional<Rule> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Rule> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Rule> findByEventType(String eventType) {
        return jpaRepository.findByEventType(eventType).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Rule> findByEventTypeAndEnabled(String eventType, boolean enabled) {
        return jpaRepository.findByEventTypeAndEnabled(eventType, enabled)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }
}
