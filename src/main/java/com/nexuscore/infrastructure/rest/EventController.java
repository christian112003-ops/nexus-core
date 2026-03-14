package com.nexuscore.infrastructure.rest;

import com.nexuscore.application.command.ProcessEventCommand;
import com.nexuscore.application.usecase.ProcessEventUseCase;
import com.nexuscore.domain.model.EventLog;
import com.nexuscore.infrastructure.rest.dto.EventDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * REST adapter for ingesting events — the primary entry point for external apps.
 * Every request runs on a Virtual Thread (Java 21 Project Loom).
 */
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Ingest domain events for rule processing")
@CrossOrigin(origins = "*")
public class EventController {

    private final ProcessEventUseCase processEventUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(
            summary = "Ingest a domain event",
            description = "Submit an event for rule evaluation. Matching rules will trigger actions automatically."
    )
    public IngestEventResponse ingest(@Valid @RequestBody IngestEventRequest request) {
        ProcessEventCommand command = new ProcessEventCommand(
                request.type(), request.payload(), request.sourceApp()
        );

        EventLog result = processEventUseCase.execute(command);

        return new IngestEventResponse(
                result.id(),
                result.eventType(),
                result.matchedRuleNames().size(),
                result.triggeredActions().size(),
                result.status(),
                result.processedAt()
        );
    }
}
