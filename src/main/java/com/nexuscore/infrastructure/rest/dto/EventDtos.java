package com.nexuscore.infrastructure.rest.dto;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.EventLog;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class EventDtos {

    /** Request body for ingesting an event */
    public record IngestEventRequest(
            @NotBlank String type,
            @NotNull Map<String, Object> payload,
            String sourceApp
    ) {}

    /** Response after event ingestion */
    public record IngestEventResponse(
            UUID eventLogId,
            String eventType,
            int matchedRules,
            int triggeredActions,
            EventLog.ProcessingStatus status,
            Instant processedAt
    ) {}

    /** Response for event log entries */
    public record EventLogResponse(
            UUID id,
            UUID eventId,
            String eventType,
            String sourceApp,
            List<String> matchedRuleNames,
            List<Action> triggeredActions,
            EventLog.ProcessingStatus status,
            String errorMessage,
            Instant processedAt
    ) {}
}
