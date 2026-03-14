package com.nexuscore.domain.model;

/**
 * A condition evaluated against an event's payload during rule matching.
 * e.g. field="amount", operator=GREATER_THAN, value="100"
 */
public record RuleCondition(
        String field,
        ConditionOperator operator,
        String value
) {

    public enum ConditionOperator {
        EQUALS,
        NOT_EQUALS,
        GREATER_THAN,
        LESS_THAN,
        CONTAINS,
        STARTS_WITH
    }
}
