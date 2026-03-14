package com.nexuscore.domain.port;

import com.nexuscore.domain.model.Action;
import com.nexuscore.domain.model.Event;

/**
 * Output port for dispatching triggered actions.
 * Each action type has a concrete infrastructure implementation.
 */
public interface ActionDispatcherPort {

    /**
     * Returns true if this dispatcher handles the given action type.
     */
    boolean supports(Action.ActionType actionType);

    /**
     * Executes the action for the given event context.
     */
    void dispatch(Action action, Event event);
}
