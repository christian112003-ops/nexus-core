package com.nexuscore.application.usecase;

import com.nexuscore.application.command.CreateRuleCommand;
import com.nexuscore.application.command.UpdateRuleCommand;
import com.nexuscore.application.query.RuleQuery;
import com.nexuscore.domain.model.Rule;
import com.nexuscore.domain.port.RuleRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Application Use Case — CRUD operations for Rules.
 * Handles both Commands (writes) and Queries (reads) for simplicity.
 * Could be split into RuleCommandService + RuleQueryService in a larger system.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RuleCrudUseCase {

    private final RuleRepositoryPort ruleRepository;

    // ── Commands (Write side) ──────────────────────────────────────────────────

    @Transactional
    public Rule createRule(CreateRuleCommand command) {
        Rule rule = Rule.create(
                command.name(),
                command.eventType(),
                command.conditions() != null ? command.conditions() : List.of(),
                command.actions(),
                command.priority()
        );
        Rule saved = ruleRepository.save(rule);
        log.info("Rule created: id={}, name='{}', eventType='{}'",
                saved.id(), saved.name(), saved.eventType());
        return saved;
    }

    @Transactional
    public Rule updateRule(UpdateRuleCommand command) {
        Rule existing = ruleRepository.findById(command.id())
                .orElseThrow(() -> new RuleNotFoundException(command.id().toString()));

        Rule updated = new Rule(
                existing.id(),
                command.name() != null ? command.name() : existing.name(),
                command.eventType() != null ? command.eventType() : existing.eventType(),
                command.conditions() != null ? command.conditions() : existing.conditions(),
                command.actions() != null ? command.actions() : existing.actions(),
                command.enabled() != null ? command.enabled() : existing.enabled(),
                command.priority() != null ? command.priority() : existing.priority()
        );

        Rule saved = ruleRepository.save(updated);
        log.info("Rule updated: id={}", saved.id());
        return saved;
    }

    @Transactional
    public void deleteRule(java.util.UUID id) {
        if (!ruleRepository.existsById(id)) {
            throw new RuleNotFoundException(id.toString());
        }
        ruleRepository.deleteById(id);
        log.info("Rule deleted: id={}", id);
    }

    @Transactional
    public Rule toggleEnabled(java.util.UUID id, boolean enabled) {
        Rule existing = ruleRepository.findById(id)
                .orElseThrow(() -> new RuleNotFoundException(id.toString()));
        Rule updated = enabled ? existing.enable() : existing.disable();
        return ruleRepository.save(updated);
    }

    // ── Queries (Read side) ────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Rule> handle(RuleQuery query) {
        return switch (query) {
            case RuleQuery.FindAll q -> ruleRepository.findAll();
            case RuleQuery.FindByEventType q -> ruleRepository.findByEventType(q.eventType());
            case RuleQuery.FindById q -> ruleRepository.findById(q.id())
                    .map(List::of).orElse(List.of());
        };
    }

    @Transactional(readOnly = true)
    public Optional<Rule> findById(java.util.UUID id) {
        return ruleRepository.findById(id);
    }

    // ── Exception ─────────────────────────────────────────────────────────────

    public static class RuleNotFoundException extends RuntimeException {
        public RuleNotFoundException(String id) {
            super("Rule not found with id: " + id);
        }
    }
}
