package com.nexuscore.infrastructure.rest;

import com.nexuscore.application.query.EventLogQuery;
import com.nexuscore.application.usecase.EventLogQueryUseCase;
import com.nexuscore.domain.model.EventLog;
import com.nexuscore.infrastructure.rest.dto.EventDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * REST adapter for retrieving event logs.
 * Also exposes an SSE (Server-Sent Events) stream for the real-time Monitor frontend.
 */
@RestController
@RequestMapping("/api/event-logs")
@RequiredArgsConstructor
@Tag(name = "Event Logs", description = "Query processed event audit logs")
@CrossOrigin(origins = "*")
public class EventLogController {

    private final EventLogQueryUseCase eventLogQueryUseCase;

    // SSE subscribers — thread-safe list of active frontend connections
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    @GetMapping
    @Operation(summary = "Get all event logs")
    public List<EventLogResponse> getAll() {
        return toResponses(eventLogQueryUseCase.handle(new EventLogQuery.FindAll()));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent event logs", description = "Returns the N most recent processed events")
    public List<EventLogResponse> getRecent(@RequestParam(defaultValue = "50") int limit) {
        return toResponses(eventLogQueryUseCase.handle(new EventLogQuery.FindRecent(limit)));
    }

    @GetMapping("/by-type/{eventType}")
    @Operation(summary = "Filter by event type")
    public List<EventLogResponse> getByEventType(@PathVariable String eventType) {
        return toResponses(eventLogQueryUseCase.handle(new EventLogQuery.FindByEventType(eventType)));
    }

    @GetMapping("/by-source/{sourceApp}")
    @Operation(summary = "Filter by source application")
    public List<EventLogResponse> getBySourceApp(@PathVariable String sourceApp) {
        return toResponses(eventLogQueryUseCase.handle(new EventLogQuery.FindBySourceApp(sourceApp)));
    }

    /**
     * SSE stream — frontend Monitor subscribes here for real-time updates.
     * Each new event log is pushed to all active subscribers.
     */
    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Real-time SSE stream of event logs")
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((e) -> emitters.remove(emitter));
        return emitter;
    }

    /**
     * Called by ProcessEventUseCase (via Spring Event or directly) to broadcast new logs.
     * For simplicity, this is exposed as a public method; in production use Spring ApplicationEvents.
     */
    public void broadcast(EventLog log) {
        EventLogResponse response = toResponse(log);
        List<SseEmitter> dead = new java.util.ArrayList<>();
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name("event-log").data(response));
            } catch (IOException e) {
                dead.add(emitter);
            }
        }
        emitters.removeAll(dead);
    }

    // ── Mapping helpers ────────────────────────────────────────────────────────

    private List<EventLogResponse> toResponses(List<EventLog> logs) {
        return logs.stream().map(this::toResponse).toList();
    }

    private EventLogResponse toResponse(EventLog l) {
        return new EventLogResponse(
                l.id(), l.eventId(), l.eventType(), l.sourceApp(),
                l.matchedRuleNames(), l.triggeredActions(),
                l.status(), l.errorMessage(), l.processedAt()
        );
    }
}
