package com.nexuscore.infrastructure.config;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.Event;
import com.nexuscore.domain.port.ActionDispatcherPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Points award dispatcher — simulates awarding loyalty points.
 * In production, call to a points ledger microservice.
 */
@Component
@Slf4j
public class AwardPointsActionDispatcher implements ActionDispatcherPort {

    @Override
    public boolean supports(Action.ActionType actionType) {
        return actionType == Action.ActionType.AWARD_POINTS;
    }

    @Override
    public void dispatch(Action action, Event event) {
        String amount = action.parameters().getOrDefault("amount", "0");
        String userId = String.valueOf(event.payload().getOrDefault("userId", "unknown"));
        log.info("[ACTION:AWARD_POINTS] → userId='{}', amount={} points, event='{}'",
                userId, amount, event.type());
        // TODO: call points ledger service
    }
}
