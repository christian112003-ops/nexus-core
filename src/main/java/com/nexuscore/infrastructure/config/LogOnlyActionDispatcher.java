package com.nexuscore.infrastructure.config;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.Event;
import com.nexuscore.domain.port.ActionDispatcherPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Log-only action dispatcher — the simplest dispatcher.
 * Just logs the action. Useful as a no-op for testing.
 */
@Component
@Slf4j
public class LogOnlyActionDispatcher implements ActionDispatcherPort {

    @Override
    public boolean supports(Action.ActionType actionType) {
        return actionType == Action.ActionType.LOG_ONLY;
    }

    @Override
    public void dispatch(Action action, Event event) {
        log.info("[ACTION:LOG_ONLY] Event='{}' from='{}' | params={}",
                event.type(), event.sourceApp(), action.parameters());
    }
}
