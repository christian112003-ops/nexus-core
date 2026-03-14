package com.nexuscore.application.query;

import java.util.Optional;
import java.util.UUID;

/**
 * CQRS Query — request to retrieve a specific Rule or all Rules.
 */
public sealed interface RuleQuery {

    record FindAll() implements RuleQuery {}

    record FindById(UUID id) implements RuleQuery {}

    record FindByEventType(String eventType) implements RuleQuery {}
}
