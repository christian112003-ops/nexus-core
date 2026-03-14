package com.nexuscore.domain.model;

import java.util.List;
import java.util.UUID;

/**
 * Pure domain model for a Rule.
 * No Spring, No JPA — this is clean domain logic only.
 */
public record Rule(
        UUID id,
        String name,
        String eventType,
        List<RuleCondition> conditions,
        List<Action> actions,
        boolean enabled,
        int priority
) {
    public static Rule create(String name, String eventType,
                               List<RuleCondition> conditions,
                               List<Action> actions, int priority) {
        return new Rule(UUID.randomUUID(), name, eventType, conditions, actions, true, priority);
    }

    public Rule disable() {
        return new Rule(id, name, eventType, conditions, actions, false, priority);
    }

    public Rule enable() {
        return new Rule(id, name, eventType, conditions, actions, true, priority);
    }
}
