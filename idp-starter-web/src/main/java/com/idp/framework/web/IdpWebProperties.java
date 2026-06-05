package com.idp.framework.web;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for idp-starter-web.
 */
@ConfigurationProperties(prefix = "idp.web")
public class IdpWebProperties {

    /** Master switch for web auto-configuration. */
    private boolean enabled = true;

    /** Error handling configuration. */
    private final ErrorHandling errorHandling = new ErrorHandling();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    @SuppressFBWarnings(value = "EI_EXPOSE_REP",
            justification = "Spring Boot ConfigurationProperties requires direct nested property reference for binding")
    public ErrorHandling getErrorHandling() { return errorHandling; }

    public static class ErrorHandling {
        /** Enable/disable global exception handler. */
        private boolean enabled = true;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
}
