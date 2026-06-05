package com.idp.framework.observability;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import java.time.Duration;

/**
 * Centralized performance metrics recording using Micrometer.
 */
public class IdpPerformanceMetrics {

    private final MeterRegistry registry;

    public IdpPerformanceMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    /**
     * Record execution time for a named operation.
     *
     * @param metricName the metric name (e.g., "idp.service.execution")
     * @param layer      the layer tag (e.g., "service", "repository")
     * @param className  the class being measured
     * @param methodName the method being measured
     * @param durationMs execution duration in milliseconds
     */
    public void recordExecution(String metricName, String layer, String className,
                                String methodName, long durationMs) {
        Timer.builder(metricName)
                .tag("layer", layer)
                .tag("class", className)
                .tag("method", methodName)
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry)
                .record(Duration.ofMillis(durationMs));
    }

    public MeterRegistry getRegistry() {
        return registry;
    }
}
