package com.nexuscore.application.command;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.RuleCondition;

import java.util.List;
import java.util.UUID;

/**
 * CQRS Command — intent to update an existing Rule.
 */
public record UpdateRuleCommand(
        UUID id,
        String name,
        String eventType,
        List<RuleCondition> conditions,
        List<Action> actions,
        Boolean enabled,
        Integer priority
) {}
