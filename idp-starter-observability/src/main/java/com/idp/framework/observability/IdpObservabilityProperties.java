package com.idp.framework.observability;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Idp observability.
 * <p>
 * This starter owns all {@code Idp.observability.*} properties.
 */
@ConfigurationProperties(prefix = "idp.observability")
public class IdpObservabilityProperties {

    /** Master switch for observability. Default: true. */
    private boolean enabled = true;

    /** Metrics configuration. */
    private final Metrics metrics = new Metrics();

    /** Tracing configuration. */
    private final Tracing tracing = new Tracing();

    /** Performance aspect thresholds. */
    private final Performance performance = new Performance();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public Metrics getMetrics() { return metrics; }
    public Tracing getTracing() { return tracing; }
    public Performance getPerformance() { return performance; }

    public static class Metrics {
        /** Enable/disable metrics collection. Default: true. */
        private boolean enabled = true;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }

    public static class Tracing {
        /** Enable/disable distributed tracing. Default: false. */
        private boolean enabled = false;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }

    public static class Performance {
        /** Log threshold in ms — operations exceeding this are logged as slow. */
        private long slowThresholdMs = 1000;

        public long getSlowThresholdMs() { return slowThresholdMs; }
        public void setSlowThresholdMs(long slowThresholdMs) { this.slowThresholdMs = slowThresholdMs; }
    }
}
