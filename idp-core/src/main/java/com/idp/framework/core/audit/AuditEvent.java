package com.idp.framework.core.audit;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * Generic audit event record. Product-neutral — consuming applications
 * define their own action vocabulary (e.g., "DOCUMENT_UPLOADED").
 */
public record AuditEvent(
        AuditActor actor,
        String action,
        String resource,
        AuditOutcome outcome,
        Instant timestamp,
        String correlationId,
        Map<String, Object> metadata
) {
    public AuditEvent {
        Objects.requireNonNull(actor, "actor must not be null");
        Objects.requireNonNull(action, "action must not be null");
        Objects.requireNonNull(outcome, "outcome must not be null");
        timestamp = (timestamp == null) ? Instant.now() : timestamp;
        metadata = (metadata == null) ? Map.of() : Map.copyOf(metadata);
    }

    /**
     * Convenience factory for a successful event with current timestamp.
     */
    public static AuditEvent success(AuditActor actor, String action, String resource, String correlationId) {
        return new AuditEvent(actor, action, resource, AuditOutcome.SUCCESS, Instant.now(), correlationId, Map.of());
    }
}
