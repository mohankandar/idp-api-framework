package com.idp.framework.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves: local profile + Idp.security.mode=none + no hmac secret starts successfully.
 * No JwtDecoder should be created in NONE mode.
 */
class SecurityModeNoneStartupTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    SecurityAutoConfiguration.class,
                    JacksonAutoConfiguration.class
            ))
            .withUserConfiguration(TestSupportConfig.class);

    @Test
    void noneModeStartsWithoutHmacSecret() {
        contextRunner
                .withPropertyValues(
                        "idp.security.enabled=true",
                        "idp.security.mode=none",
                        "spring.profiles.active=local"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(SecurityFilterChain.class);
                    assertThat(context).doesNotHaveBean("IdpJwtDecoder");
                });
    }

    @Test
    void noneModeDoesNotRequireJwtConfig() {
        contextRunner
                .withPropertyValues(
                        "idp.security.enabled=true",
                        "idp.security.mode=NONE",
                        "spring.profiles.active=dev"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                });
    }

    @Test
    void jwtModeWithIssuerUriDoesNotRequireHmacSecret() {
        // Verify the HmacJwtDecoderCondition does NOT match when hmacSecret is absent
        var env = new org.springframework.mock.env.MockEnvironment();
        env.setProperty("idp.security.enabled", "true");
        env.setProperty("idp.security.mode", "jwt");
        // issuer-uri set but NO hmac-secret
        env.setProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri", "https://issuer.example.com");

        var condition = new HmacJwtDecoderCondition();
        var context = org.mockito.Mockito.mock(org.springframework.context.annotation.ConditionContext.class);
        org.mockito.Mockito.when(context.getEnvironment()).thenReturn(env);

        var outcome = condition.getMatchOutcome(context, null);
        assertThat(outcome.isMatch()).isFalse();
        assertThat(outcome.getMessage()).contains("hmac-secret is not configured");
    }

    @Configuration
    @EnableWebSecurity
    static class TestSupportConfig {
        @Bean
        HandlerMappingIntrospector handlerMappingIntrospector() {
            return new HandlerMappingIntrospector();
        }
    }
}
