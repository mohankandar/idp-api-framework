package com.idp.framework.observability;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AOP aspect measuring execution time of @Service and @Repository layer methods.
 * Records metrics via {@link IdpPerformanceMetrics}.
 */
@Aspect
public class IdpLayerPerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(IdpLayerPerformanceAspect.class);

    private final IdpPerformanceMetrics metrics;
    private final IdpObservabilityProperties properties;

    public IdpLayerPerformanceAspect(IdpPerformanceMetrics metrics, IdpObservabilityProperties properties) {
        this.metrics = metrics;
        this.properties = properties;
    }

    @Around("@within(org.springframework.stereotype.Service)")
    public Object measureService(ProceedingJoinPoint pjp) throws Throwable {
        return measure(pjp, "service");
    }

    @Around("@within(org.springframework.stereotype.Repository)")
    public Object measureRepository(ProceedingJoinPoint pjp) throws Throwable {
        return measure(pjp, "repository");
    }

    private Object measure(ProceedingJoinPoint pjp, String layer) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return pjp.proceed();
        } finally {
            long durationMs = System.currentTimeMillis() - start;
            String className = pjp.getTarget().getClass().getSimpleName();
            String methodName = pjp.getSignature().getName();

            metrics.recordExecution("idp." + layer + ".execution", layer, className, methodName, durationMs);

            if (durationMs > properties.getPerformance().getSlowThresholdMs()) {
                log.warn("Slow {} execution: {}.{} took {}ms (threshold={}ms)",
                        layer, className, methodName, durationMs,
                        properties.getPerformance().getSlowThresholdMs());
            }
        }
    }
}
