package com.idp.framework.audit;

/**
 * Exception thrown when audit event publishing fails and {@code Idp.audit.fail-on-error=true}.
 */
public class AuditPublishException extends RuntimeException {

    public AuditPublishException(String message, Throwable cause) {
        super(message, cause);
    }
}
