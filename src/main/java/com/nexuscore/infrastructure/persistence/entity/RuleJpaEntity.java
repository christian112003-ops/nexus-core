package com.nexuscore.infrastructure.persistence.entity;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.RuleCondition;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * JPA entity — lives in Infrastructure only.
 * The domain never sees this class.
 */
@Entity
@Table(name = "rules", indexes = {
        @Index(name = "idx_rules_event_type", columnList = "event_type"),
        @Index(name = "idx_rules_enabled", columnList = "enabled")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleJpaEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = false)
    private int priority;

    @Column(columnDefinition = "text")
    @Convert(converter = RuleConditionListConverter.class)
    private List<RuleCondition> conditions;

    @Column(columnDefinition = "text")
    @Convert(converter = ActionListConverter.class)
    private List<Action> actions;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
