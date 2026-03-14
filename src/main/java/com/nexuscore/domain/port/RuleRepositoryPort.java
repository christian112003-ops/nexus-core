package com.nexuscore.domain.port;

import com.nexuscore.domain.model.Rule;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port — the domain asks for this, infrastructure implements it.
 * Hexagonal architecture: dependency inversion at its finest.
 */
public interface RuleRepositoryPort {

    Rule save(Rule rule);

    Optional<Rule> findById(UUID id);

    List<Rule> findAll();

    List<Rule> findByEventType(String eventType);

    List<Rule> findByEventTypeAndEnabled(String eventType, boolean enabled);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
