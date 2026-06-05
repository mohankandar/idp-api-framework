package com.idp.framework.audit;

/**
 * Audit event output mode.
 */
public enum AuditMode {

    /** Write audit events as structured JSON to a dedicated audit logger. */
    LOG,

    /** Persist audit events to a database (extension point — consumer implements repository). */
    DATABASE,

    /** Publish audit events to an event bus/message broker (extension point). */
    EVENT
}
