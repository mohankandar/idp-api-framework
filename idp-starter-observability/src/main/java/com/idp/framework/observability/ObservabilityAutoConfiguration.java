package com.idp.framework.observability;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configuration for Idp observability: metrics and performance monitoring.
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "idp.observability", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(MeterRegistry.class)
@EnableConfigurationProperties(IdpObservabilityProperties.class)
public class ObservabilityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "idp.observability.metrics", name = "enabled", havingValue = "true", matchIfMissing = true)
    public IdpPerformanceMetrics idpPerformanceMetrics(MeterRegistry registry) {
        return new IdpPerformanceMetrics(registry);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(IdpPerformanceMetrics.class)
    public IdpLayerPerformanceAspect idpLayerPerformanceAspect(IdpPerformanceMetrics metrics,
                                                                IdpObservabilityProperties properties) {
        return new IdpLayerPerformanceAspect(metrics, properties);
    }
}
