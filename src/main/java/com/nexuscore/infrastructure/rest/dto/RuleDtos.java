package com.nexuscore.infrastructure.rest.dto;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.RuleCondition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public class RuleDtos {

    /** Request body for creating a Rule */
    public record CreateRuleRequest(
            @NotBlank String name,
            @NotBlank String eventType,
            List<RuleCondition> conditions,
            @NotNull List<Action> actions,
            int priority
    ) {}

    /** Request body for updating a Rule (all fields optional) */
    public record UpdateRuleRequest(
            String name,
            String eventType,
            List<RuleCondition> conditions,
            List<Action> actions,
            Boolean enabled,
            Integer priority
    ) {}

    /** Response body for a Rule */
    public record RuleResponse(
            UUID id,
            String name,
            String eventType,
            List<RuleCondition> conditions,
            List<Action> actions,
            boolean enabled,
            int priority
    ) {}
}
