package com.nexuscore.infrastructure.rest;

import com.nexuscore.application.command.CreateRuleCommand;
import com.nexuscore.application.command.UpdateRuleCommand;
import com.nexuscore.application.query.RuleQuery;
import com.nexuscore.application.usecase.RuleCrudUseCase;
import com.nexuscore.domain.model.Rule;
import com.nexuscore.infrastructure.rest.dto.RuleDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST adapter (primary adapter) — exposes Rule management via HTTP.
 * Translates HTTP concerns to Commands/Queries passed to the application layer.
 */
@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Rules", description = "Configure dynamic event-processing rules")
@CrossOrigin(origins = "*")
public class RuleController {

    private final RuleCrudUseCase ruleCrudUseCase;

    @GetMapping
    @Operation(summary = "List all rules")
    public List<RuleResponse> getAll() {
        return ruleCrudUseCase.handle(new RuleQuery.FindAll())
                .stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a rule by ID")
    public ResponseEntity<RuleResponse> getById(@PathVariable UUID id) {
        return ruleCrudUseCase.findById(id)
                .map(r -> ResponseEntity.ok(toResponse(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-event/{eventType}")
    @Operation(summary = "Get rules by event type")
    public List<RuleResponse> getByEventType(@PathVariable String eventType) {
        return ruleCrudUseCase.handle(new RuleQuery.FindByEventType(eventType))
                .stream().map(this::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new rule")
    public RuleResponse create(@Valid @RequestBody CreateRuleRequest request) {
        CreateRuleCommand cmd = new CreateRuleCommand(
                request.name(), request.eventType(),
                request.conditions(), request.actions(), request.priority()
        );
        return toResponse(ruleCrudUseCase.createRule(cmd));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a rule")
    public ResponseEntity<RuleResponse> update(@PathVariable UUID id,
                                                @RequestBody UpdateRuleRequest request) {
        try {
            UpdateRuleCommand cmd = new UpdateRuleCommand(
                    id, request.name(), request.eventType(),
                    request.conditions(), request.actions(),
                    request.enabled(), request.priority()
            );
            return ResponseEntity.ok(toResponse(ruleCrudUseCase.updateRule(cmd)));
        } catch (RuleCrudUseCase.RuleNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/enable")
    @Operation(summary = "Enable a rule")
    public ResponseEntity<RuleResponse> enable(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(toResponse(ruleCrudUseCase.toggleEnabled(id, true)));
        } catch (RuleCrudUseCase.RuleNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/disable")
    @Operation(summary = "Disable a rule")
    public ResponseEntity<RuleResponse> disable(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(toResponse(ruleCrudUseCase.toggleEnabled(id, false)));
        } catch (RuleCrudUseCase.RuleNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a rule")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        try {
            ruleCrudUseCase.deleteRule(id);
            return ResponseEntity.noContent().build();
        } catch (RuleCrudUseCase.RuleNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private RuleResponse toResponse(Rule r) {
        return new RuleResponse(r.id(), r.name(), r.eventType(),
                r.conditions(), r.actions(), r.enabled(), r.priority());
    }
}
