package com.idp.framework.autoconfigure;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Shared app-level properties for the Idp framework.
 * <p>
 * Contains ONLY shared app-level properties (app name, logging masking).
 * Module-specific feature flags belong in each starter's own properties class.
 */
@ConfigurationProperties(prefix = "idp")
public class IdpProperties {

    /**
     * Friendly application name for logs and metrics.
     * Defaults to spring.application.name when present.
     */
    private String appName;

    private final Logging logging = new Logging();

    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }

    @SuppressFBWarnings(value = "EI_EXPOSE_REP",
            justification = "Spring Boot ConfigurationProperties requires direct nested property reference for binding")
    public Logging getLogging() { return logging; }

    public static class Logging {
        /** When true, log masking filters will redact sensitive patterns. */
        private boolean maskingEnabled = true;

        public boolean isMaskingEnabled() { return maskingEnabled; }
        public void setMaskingEnabled(boolean maskingEnabled) { this.maskingEnabled = maskingEnabled; }
    }
}
