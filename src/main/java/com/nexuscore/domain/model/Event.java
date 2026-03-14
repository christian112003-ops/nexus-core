package com.nexuscore.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Domain event sent by external applications to Nexus-Core.
 * Immutable, pure Java record.
 */
public record Event(
        UUID id,
        String type,
        Map<String, Object> payload,
        String sourceApp,
        Instant occurredAt
) {
    public static Event of(String type, Map<String, Object> payload, String sourceApp) {
        return new Event(UUID.randomUUID(), type, Map.copyOf(payload), sourceApp, Instant.now());
    }
}
