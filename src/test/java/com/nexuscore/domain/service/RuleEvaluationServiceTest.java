package com.nexuscore.domain.service;

import com.nexuscore.domain.model.*;
import com.nexuscore.domain.model.Action.ActionType;
import com.nexuscore.domain.model.RuleCondition.ConditionOperator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pure unit test for RuleEvaluationService.
 * No Spring context, no database — just Java.
 * This is what makes Hexagonal Architecture worth it.
 */
@DisplayName("RuleEvaluationService")
class RuleEvaluationServiceTest {

    private RuleEvaluationService service;

    @BeforeEach
    void setUp() {
        service = new RuleEvaluationService();
    }

    @Nested
    @DisplayName("Rule matching")
    class RuleMatching {

        @Test
        @DisplayName("should match rule when event type matches and no conditions")
        void shouldMatchRuleWithNoConditions() {
            Rule rule = Rule.create("Welcome Email", "user.registered",
                    List.of(), List.of(new Action(ActionType.SEND_EMAIL, Map.of())), 0);
            Event event = Event.of("user.registered", Map.of("userId", "abc"), "shop-app");

            List<Rule> matched = service.evaluate(List.of(rule), event);

            assertThat(matched).hasSize(1);
            assertThat(matched.get(0).name()).isEqualTo("Welcome Email");
        }

        @Test
        @DisplayName("should not match rule when event type differs")
        void shouldNotMatchDifferentEventType() {
            Rule rule = Rule.create("Points Award", "order.completed",
                    List.of(), List.of(new Action(ActionType.AWARD_POINTS, Map.of())), 0);
            Event event = Event.of("user.registered", Map.of(), "app");

            List<Rule> matched = service.evaluate(List.of(rule), event);

            assertThat(matched).isEmpty();
        }

        @Test
        @DisplayName("should not match disabled rule")
        void shouldNotMatchDisabledRule() {
            Rule rule = Rule.create("Test", "user.registered",
                    List.of(), List.of(), 0).disable();
            Event event = Event.of("user.registered", Map.of(), "app");

            List<Rule> matched = service.evaluate(List.of(rule), event);

            assertThat(matched).isEmpty();
        }

        @Test
        @DisplayName("should return rules sorted by priority")
        void shouldSortByPriority() {
            Rule lowPriority = Rule.create("Low", "test.event", List.of(), List.of(), 10);
            Rule highPriority = Rule.create("High", "test.event", List.of(), List.of(), 1);
            Event event = Event.of("test.event", Map.of(), "app");

            List<Rule> matched = service.evaluate(List.of(lowPriority, highPriority), event);

            assertThat(matched).hasSize(2);
            assertThat(matched.get(0).name()).isEqualTo("High");
            assertThat(matched.get(1).name()).isEqualTo("Low");
        }
    }

    @Nested
    @DisplayName("Condition evaluation")
    class ConditionEvaluation {

        @Test
        @DisplayName("EQUALS condition matches correctly")
        void equalsCondition() {
            Rule rule = Rule.create("VIP Alert", "user.purchased",
                    List.of(new RuleCondition("tier", ConditionOperator.EQUALS, "gold")),
                    List.of(), 0);
            Event goldUser = Event.of("user.purchased", Map.of("tier", "gold"), "app");
            Event silverUser = Event.of("user.purchased", Map.of("tier", "silver"), "app");

            assertThat(service.evaluate(List.of(rule), goldUser)).hasSize(1);
            assertThat(service.evaluate(List.of(rule), silverUser)).isEmpty();
        }

        @Test
        @DisplayName("GREATER_THAN condition matches numeric values")
        void greaterThanCondition() {
            Rule rule = Rule.create("Big Order", "order.completed",
                    List.of(new RuleCondition("amount", ConditionOperator.GREATER_THAN, "100")),
                    List.of(), 0);
            Event bigOrder = Event.of("order.completed", Map.of("amount", "150.5"), "app");
            Event smallOrder = Event.of("order.completed", Map.of("amount", "50"), "app");

            assertThat(service.evaluate(List.of(rule), bigOrder)).hasSize(1);
            assertThat(service.evaluate(List.of(rule), smallOrder)).isEmpty();
        }

        @Test
        @DisplayName("CONTAINS condition matches string substrings")
        void containsCondition() {
            Rule rule = Rule.create("Email Alert", "user.action",
                    List.of(new RuleCondition("email", ConditionOperator.CONTAINS, "@vip.com")),
                    List.of(), 0);
            Event vipEvent = Event.of("user.action", Map.of("email", "john@vip.com"), "app");
            Event normalEvent = Event.of("user.action", Map.of("email", "jane@gmail.com"), "app");

            assertThat(service.evaluate(List.of(rule), vipEvent)).hasSize(1);
            assertThat(service.evaluate(List.of(rule), normalEvent)).isEmpty();
        }

        @Test
        @DisplayName("returns false when payload field is missing")
        void missingFieldReturnsFalse() {
            Rule rule = Rule.create("Test", "test.event",
                    List.of(new RuleCondition("nonExistentField", ConditionOperator.EQUALS, "value")),
                    List.of(), 0);
            Event event = Event.of("test.event", Map.of("otherField", "value"), "app");

            assertThat(service.evaluate(List.of(rule), event)).isEmpty();
        }
    }

    @Nested
    @DisplayName("Action collection")
    class ActionCollection {

        @Test
        @DisplayName("collects all actions from multiple matched rules")
        void collectsAllActions() {
            Action emailAction = new Action(ActionType.SEND_EMAIL, Map.of());
            Action pointsAction = new Action(ActionType.AWARD_POINTS, Map.of("amount", "50"));

            Rule rule1 = Rule.create("R1", "order.completed", List.of(), List.of(emailAction), 0);
            Rule rule2 = Rule.create("R2", "order.completed", List.of(), List.of(pointsAction), 1);

            List<Action> actions = service.collectActions(List.of(rule1, rule2));

            assertThat(actions).hasSize(2);
            assertThat(actions).extracting(Action::type)
                    .containsExactly(ActionType.SEND_EMAIL, ActionType.AWARD_POINTS);
        }
    }
}
