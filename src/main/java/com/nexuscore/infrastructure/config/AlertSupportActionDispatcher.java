package com.nexuscore.infrastructure.config;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.Event;
import com.nexuscore.domain.port.ActionDispatcherPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Support alert dispatcher — simulates alerting the support team.
 * In production, send to Slack, PagerDuty, or internal alerting system.
 */
@Component
@Slf4j
public class AlertSupportActionDispatcher implements ActionDispatcherPort {

    @Override
    public boolean supports(Action.ActionType actionType) {
        return actionType == Action.ActionType.ALERT_SUPPORT;
    }

    @Override
    public void dispatch(Action action, Event event) {
        String channel = action.parameters().getOrDefault("channel", "#alerts");
        String message = action.parameters().getOrDefault("message",
                "Event '%s' triggered a support alert".formatted(event.type()));
        log.warn("[ACTION:ALERT_SUPPORT] → channel='{}', message='{}', payload={}",
                channel, message, event.payload());
        // TODO: integrate with Slack/PagerDuty
    }
}
