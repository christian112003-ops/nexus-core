package com.nexuscore.application.usecase;

import com.nexuscore.application.command.ProcessEventCommand;
import com.nexuscore.domain.model.*;
import com.nexuscore.domain.port.ActionDispatcherPort;
import com.nexuscore.domain.port.EventLogRepositoryPort;
import com.nexuscore.domain.port.RuleRepositoryPort;
import com.nexuscore.domain.service.RuleEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Application Use Case — orchestrates event processing.
 * This is the "Write" side of CQRS.
 *
 * Runs on Virtual Threads (called from VirtualThread-backed HTTP executor).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessEventUseCase {

    private final RuleRepositoryPort ruleRepository;
    private final EventLogRepositoryPort eventLogRepository;
    private final RuleEvaluationService evaluationService;
    private final List<ActionDispatcherPort> dispatchers;

    @Transactional
    public EventLog execute(ProcessEventCommand command) {
        Event event = command.toDomain();
        log.info("[{}] Processing event type='{}' from sourceApp='{}'",
                Thread.currentThread().getName(), event.type(), event.sourceApp());

        try {
            // 1. Load candidate rules for this event type
            List<Rule> candidates = ruleRepository.findByEventTypeAndEnabled(event.type(), true);

            // 2. Evaluate rules against event payload
            List<Rule> matched = evaluationService.evaluate(candidates, event);

            if (matched.isEmpty()) {
                log.info("No rules matched for event type='{}'", event.type());
                EventLog noMatch = EventLog.noMatch(event);
                return eventLogRepository.save(noMatch);
            }

            // 3. Collect triggered actions
            List<Action> actions = evaluationService.collectActions(matched);
            log.info("{} rule(s) matched, dispatching {} action(s)", matched.size(), actions.size());

            // 4. Dispatch each action via the appropriate port
            for (Action action : actions) {
                dispatchers.stream()
                        .filter(d -> d.supports(action.type()))
                        .findFirst()
                        .ifPresentOrElse(
                                d -> d.dispatch(action, event),
                                () -> log.warn("No dispatcher found for action type: {}", action.type())
                        );
            }

            // 5. Persist audit log
            List<String> ruleNames = matched.stream().map(Rule::name).toList();
            EventLog log_ = EventLog.success(event, ruleNames, actions);
            return eventLogRepository.save(log_);

        } catch (Exception e) {
            log.error("Failed to process event type='{}': {}", event.type(), e.getMessage(), e);
            EventLog failLog = EventLog.failed(event, e.getMessage());
            return eventLogRepository.save(failLog);
        }
    }
}
