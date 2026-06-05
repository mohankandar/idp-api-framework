package com.idp.framework.platform;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;

/**
 * Minimal platform auto-configuration.
 * <p>
 * Provides safe Jackson/ObjectMapper defaults for the framework.
 * Does NOT provide web filters, error handlers, security, Feign, or performance aspects.
 */
@AutoConfiguration
@ConditionalOnClass(ObjectMapper.class)
public class PlatformAutoConfiguration {

    /**
     * Customize Jackson ObjectMapper with safe framework defaults:
     * - ISO-8601 date/time serialization (no timestamps)
     * - Ignore unknown properties on deserialization
     * - NON_NULL inclusion (skip null fields)
     * - JavaTimeModule registered
     */
    @Bean
    @ConditionalOnMissingBean
    public Jackson2ObjectMapperBuilderCustomizer idpJacksonCustomizer() {
        return builder -> builder
                .featuresToDisable(
                        SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,
                        DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES
                )
                .serializationInclusion(JsonInclude.Include.NON_NULL)
                .modules(new JavaTimeModule());
    }
}
