package com.idp.framework.core.audit;

/**
 * Represents the entity performing an auditable action.
 *
 * @param id   Principal identifier (network ID, service account name, etc.)
 * @param type Actor type: "user", "system", "service", "api-key"
 * @param name Human-readable display name (nullable)
 */
public record AuditActor(String id, String type, String name) {

    public static AuditActor system(String serviceName) {
        return new AuditActor(serviceName, "system", serviceName);
    }

    public static AuditActor user(String id, String name) {
        return new AuditActor(id, "user", name);
    }

    public static AuditActor apiKey(String clientId) {
        return new AuditActor(clientId, "api-key", clientId);
    }
}
