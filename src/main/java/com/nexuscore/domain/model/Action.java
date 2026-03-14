package com.nexuscore.domain.model;

import java.util.Map;

/**
 * Represents a triggered action when a rule matches.
 */
public record Action(
        ActionType type,
        Map<String, String> parameters
) {

    public enum ActionType {
        SEND_EMAIL,
        AWARD_POINTS,
        ALERT_SUPPORT,
        WEBHOOK,
        LOG_ONLY
    }
}
