package com.idp.framework.test.audit;

import com.idp.framework.core.audit.AuditEvent;
import com.idp.framework.core.audit.AuditEventPublisher;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * In-memory test double for {@link AuditEventPublisher}.
 * <p>
 * Captures published events for assertion in tests.
 */
public class InMemoryAuditEventPublisher implements AuditEventPublisher {

    private final List<AuditEvent> events = new CopyOnWriteArrayList<>();

    @Override
    public void publish(AuditEvent event) {
        if (event != null) {
            events.add(event);
        }
    }

    /** Get all published events. */
    public List<AuditEvent> getEvents() {
        return List.copyOf(events);
    }

    /** Get the last published event, or null if none. */
    public AuditEvent getLastEvent() {
        return events.isEmpty() ? null : events.get(events.size() - 1);
    }

    /** Get the count of published events. */
    public int getEventCount() {
        return events.size();
    }

    /** Clear all captured events. */
    public void clear() {
        events.clear();
    }
}
