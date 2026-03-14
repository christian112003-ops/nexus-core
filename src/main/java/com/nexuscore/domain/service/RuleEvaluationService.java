package com.nexuscore.domain.service;

import com.nexuscore.domain.model.*;
import com.nexuscore.domain.model.RuleCondition.ConditionOperator;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Core domain service — pure Java, zero Spring dependencies.
 * Evaluates which rules match a given event and returns triggered actions.
 *
 * This is the heart of Nexus-Core.
 */
public class RuleEvaluationService {

    /**
     * Given a list of enabled rules and an event, returns only the rules that match.
     * Rules are sorted by priority (lower number = higher priority) and all matching rules fire.
     */
    public List<Rule> evaluate(List<Rule> candidateRules, Event event) {
        return candidateRules.stream()
                .filter(Rule::enabled)
                .filter(rule -> rule.eventType().equals(event.type()))
                .filter(rule -> allConditionsMatch(rule.conditions(), event.payload()))
                .sorted((a, b) -> Integer.compare(a.priority(), b.priority()))
                .toList();
    }

    /**
     * Collects all actions from matched rules (deduplication not applied intentionally —
     * multiple rules may legitimately trigger the same action type).
     */
    public List<Action> collectActions(List<Rule> matchedRules) {
        return matchedRules.stream()
                .flatMap(rule -> rule.actions().stream())
                .toList();
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    private boolean allConditionsMatch(List<RuleCondition> conditions, Map<String, Object> payload) {
        if (conditions == null || conditions.isEmpty()) {
            return true; // No conditions = always matches
        }
        return conditions.stream().allMatch(condition -> evaluateCondition(condition, payload));
    }

    private boolean evaluateCondition(RuleCondition condition, Map<String, Object> payload) {
        Object rawValue = payload.get(condition.field());
        if (rawValue == null) {
            return false;
        }

        String payloadStr = String.valueOf(rawValue);
        String conditionValue = condition.value();
        ConditionOperator op = condition.operator();

        return switch (op) {
            case EQUALS -> Objects.equals(payloadStr, conditionValue);
            case NOT_EQUALS -> !Objects.equals(payloadStr, conditionValue);
            case CONTAINS -> payloadStr.contains(conditionValue);
            case STARTS_WITH -> payloadStr.startsWith(conditionValue);
            case GREATER_THAN -> compareNumeric(payloadStr, conditionValue) > 0;
            case LESS_THAN -> compareNumeric(payloadStr, conditionValue) < 0;
        };
    }

    private int compareNumeric(String a, String b) {
        try {
            double da = Double.parseDouble(a);
            double db = Double.parseDouble(b);
            return Double.compare(da, db);
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }
}
