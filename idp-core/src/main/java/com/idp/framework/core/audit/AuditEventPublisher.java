package com.idp.framework.core.audit;

/**
 * Contract for publishing audit events. Implementations are provided
 * by idp-starter-audit (log mode, database mode, event mode).
 * <p>
 * Consuming applications inject this interface and call {@link #publish(AuditEvent)}.
 * The framework wires the appropriate implementation based on configuration.
 */
public interface AuditEventPublisher {

    /**
     * Publish an audit event.
     *
     * @param event the audit event to publish (must not be null)
     */
    void publish(AuditEvent event);
}
