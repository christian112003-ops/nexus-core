package com.nexuscore.application.command;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.RuleCondition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * CQRS Command — intent to create a new Rule.
 * Immutable record, validated at the REST adapter boundary.
 */
public record CreateRuleCommand(
        @NotBlank String name,
        @NotBlank String eventType,
        List<RuleCondition> conditions,
        @NotNull List<Action> actions,
        int priority
) {}
