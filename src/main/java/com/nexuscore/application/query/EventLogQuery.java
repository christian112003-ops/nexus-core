package com.nexuscore.application.query;

/**
 * CQRS Query — request to retrieve EventLogs.
 */
public sealed interface EventLogQuery {

    record FindAll() implements EventLogQuery {}

    record FindRecent(int limit) implements EventLogQuery {}

    record FindByEventType(String eventType) implements EventLogQuery {}

    record FindBySourceApp(String sourceApp) implements EventLogQuery {}
}
