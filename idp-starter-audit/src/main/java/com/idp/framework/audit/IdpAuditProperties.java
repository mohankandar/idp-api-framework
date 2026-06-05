package com.idp.framework.audit;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Idp audit event publishing.
 * <p>
 * This starter owns all {@code Idp.audit.*} properties.
 */
@ConfigurationProperties(prefix = "idp.audit")
public class IdpAuditProperties {

    /** Master switch for audit auto-configuration. Default: false. */
    private boolean enabled = false;

    /** Audit output mode: log, database, event. Default: log. */
    private AuditMode mode = AuditMode.LOG;

    /**
     * Failure behavior:
     * - true: propagate exception to caller on publish failure
     * - false: log error and continue (best-effort)
     */
    private boolean failOnError = false;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public AuditMode getMode() { return mode; }
    public void setMode(AuditMode mode) { this.mode = mode; }

    public boolean isFailOnError() { return failOnError; }
    public void setFailOnError(boolean failOnError) { this.failOnError = failOnError; }
}
