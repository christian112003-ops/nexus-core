package com.nexuscore.infrastructure.persistence.entity;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.EventLog;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * JPA entity for EventLog. Infrastructure only.
 */
@Entity
@Table(name = "event_logs", indexes = {
        @Index(name = "idx_event_logs_type", columnList = "event_type"),
        @Index(name = "idx_event_logs_source", columnList = "source_app"),
        @Index(name = "idx_event_logs_status", columnList = "status"),
        @Index(name = "idx_event_logs_processed", columnList = "processed_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventLogJpaEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "event_id", columnDefinition = "uuid")
    private UUID eventId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "source_app", length = 100)
    private String sourceApp;

    @Column(name = "matched_rule_names", columnDefinition = "text")
    @Convert(converter = StringListConverter.class)
    private List<String> matchedRuleNames;

    @Column(name = "triggered_actions", columnDefinition = "text")
    @Convert(converter = ActionListConverter.class)
    private List<Action> triggeredActions;

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private EventLog.ProcessingStatus status;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @Column(name = "processed_at")
    private Instant processedAt;
}
