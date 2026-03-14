package com.nexuscore.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Audit record of a processed event and which rules matched.
 */
public record EventLog(
        UUID id,
        UUID eventId,
        String eventType,
        String sourceApp,
        List<String> matchedRuleNames,
        List<Action> triggeredActions,
        ProcessingStatus status,
        String errorMessage,
        Instant processedAt
) {
    public enum ProcessingStatus {
        SUCCESS, PARTIAL_FAILURE, FAILED, NO_RULES_MATCHED
    }

    public static EventLog success(Event event, List<String> ruleNames, List<Action> actions) {
        return new EventLog(
                UUID.randomUUID(), event.id(), event.type(), event.sourceApp(),
                ruleNames, actions, ProcessingStatus.SUCCESS, null, Instant.now()
        );
    }

    public static EventLog noMatch(Event event) {
        return new EventLog(
                UUID.randomUUID(), event.id(), event.type(), event.sourceApp(),
                List.of(), List.of(), ProcessingStatus.NO_RULES_MATCHED, null, Instant.now()
        );
    }

    public static EventLog failed(Event event, String error) {
        return new EventLog(
                UUID.randomUUID(), event.id(), event.type(), event.sourceApp(),
                List.of(), List.of(), ProcessingStatus.FAILED, error, Instant.now()
        );
    }
}
