package com.nexuscore.infrastructure.config;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.Event;
import com.nexuscore.domain.port.ActionDispatcherPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Email action dispatcher — simulates sending an email.
 * In production, wire in Spring Mail or send via Mailgun/SendGrid API.
 */
@Component
@Slf4j
public class EmailActionDispatcher implements ActionDispatcherPort {

    @Override
    public boolean supports(Action.ActionType actionType) {
        return actionType == Action.ActionType.SEND_EMAIL;
    }

    @Override
    public void dispatch(Action action, Event event) {
        String to = action.parameters().getOrDefault("to", "team@example.com");
        String subject = action.parameters().getOrDefault("subject", "Nexus-Core Notification");
        log.info("[ACTION:SEND_EMAIL] → to='{}', subject='{}', triggered by event='{}'",
                to, subject, event.type());
        // TODO: integrate with Spring Mail / external mail service
    }
}
