package com.nexuscore.application.command;

import com.nexuscore.domain.model.Event;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * CQRS Command — intent to process an incoming event.
 */
public record ProcessEventCommand(
        @NotBlank String type,
        @NotNull Map<String, Object> payload,
        String sourceApp
) {
    public Event toDomain() {
        return Event.of(type, payload, sourceApp != null ? sourceApp : "unknown");
    }
}
