package com.nexuscore.application.usecase;

import com.nexuscore.application.command.ProcessEventCommand;
import com.nexuscore.domain.model.*;
import com.nexuscore.domain.model.Action.ActionType;
import com.nexuscore.domain.port.ActionDispatcherPort;
import com.nexuscore.domain.port.EventLogRepositoryPort;
import com.nexuscore.domain.port.RuleRepositoryPort;
import com.nexuscore.domain.service.RuleEvaluationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for ProcessEventUseCase.
 * Uses Mockito to isolate the use case from infrastructure.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProcessEventUseCase")
class ProcessEventUseCaseTest {

    @Mock private RuleRepositoryPort ruleRepository;
    @Mock private EventLogRepositoryPort eventLogRepository;
    @Mock private ActionDispatcherPort dispatcher;

    private ProcessEventUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ProcessEventUseCase(
                ruleRepository,
                eventLogRepository,
                new RuleEvaluationService(),
                List.of(dispatcher)
        );
    }

    @Test
    @DisplayName("should process event, dispatch action, and save SUCCESS log")
    void shouldProcessAndDispatchAction() {
        // Arrange
        Rule rule = Rule.create("Welcome", "user.registered",
                List.of(),
                List.of(new Action(ActionType.SEND_EMAIL, Map.of("to", "admin@test.com"))), 0);

        when(ruleRepository.findByEventTypeAndEnabled("user.registered", true))
                .thenReturn(List.of(rule));
        when(dispatcher.supports(ActionType.SEND_EMAIL)).thenReturn(true);
        when(eventLogRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProcessEventCommand command = new ProcessEventCommand(
                "user.registered", Map.of("userId", "123"), "test-app");

        // Act
        EventLog result = useCase.execute(command);

        // Assert
        assertThat(result.status()).isEqualTo(EventLog.ProcessingStatus.SUCCESS);
        assertThat(result.matchedRuleNames()).containsExactly("Welcome");
        assertThat(result.triggeredActions()).hasSize(1);
        verify(dispatcher).dispatch(any(Action.class), any(Event.class));
        verify(eventLogRepository).save(any());
    }

    @Test
    @DisplayName("should save NO_RULES_MATCHED log when no rules match")
    void shouldSaveNoMatchLog() {
        when(ruleRepository.findByEventTypeAndEnabled("unknown.event", true))
                .thenReturn(List.of());
        when(eventLogRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProcessEventCommand command = new ProcessEventCommand(
                "unknown.event", Map.of(), "test-app");

        EventLog result = useCase.execute(command);

        assertThat(result.status()).isEqualTo(EventLog.ProcessingStatus.NO_RULES_MATCHED);
        verify(dispatcher, never()).dispatch(any(), any());
    }

    @Test
    @DisplayName("should save FAILED log when exception occurs")
    void shouldSaveFailedLogOnException() {
        when(ruleRepository.findByEventTypeAndEnabled(any(), anyBoolean()))
                .thenThrow(new RuntimeException("DB connection lost"));
        when(eventLogRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProcessEventCommand command = new ProcessEventCommand(
                "order.completed", Map.of(), "shop-app");

        EventLog result = useCase.execute(command);

        assertThat(result.status()).isEqualTo(EventLog.ProcessingStatus.FAILED);
        assertThat(result.errorMessage()).contains("DB connection lost");
    }
}
