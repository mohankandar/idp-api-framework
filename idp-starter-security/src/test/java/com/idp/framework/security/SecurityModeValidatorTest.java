package com.idp.framework.security;

import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.mock.env.MockEnvironment;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatNoException;

/**
 * Verifies fail-closed security mode validation behavior.
 * These tests protect: mode=none blocked in prod, jwt fails without config, api-key fails without clients.
 */
class SecurityModeValidatorTest {

    private final ApplicationArguments args = new DefaultApplicationArguments();

    @Test
    void noneMode_blockedInProductionProfile() {
        SecurityProperties props = new SecurityProperties();
        props.setMode(SecurityMode.NONE);
        props.setAllowInsecureMode(false);

        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("prod");

        SecurityModeValidator validator = new SecurityModeValidator(props, env);

        assertThatThrownBy(() -> validator.run(args))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SECURITY FAIL-CLOSED")
                .hasMessageContaining("NONE");
    }

    @Test
    void noneMode_blockedInStagingProfile() {
        SecurityProperties props = new SecurityProperties();
        props.setMode(SecurityMode.NONE);
        props.setAllowInsecureMode(false);

        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("staging");

        SecurityModeValidator validator = new SecurityModeValidator(props, env);

        assertThatThrownBy(() -> validator.run(args))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SECURITY FAIL-CLOSED");
    }

    @Test
    void noneMode_allowedInProductionWhenExplicitlyOverridden() {
        SecurityProperties props = new SecurityProperties();
        props.setMode(SecurityMode.NONE);
        props.setAllowInsecureMode(true);

        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("prod");

        SecurityModeValidator validator = new SecurityModeValidator(props, env);

        assertThatNoException().isThrownBy(() -> validator.run(args));
    }

    @Test
    void noneMode_allowedInLocalProfile() {
        SecurityProperties props = new SecurityProperties();
        props.setMode(SecurityMode.NONE);
        props.setAllowInsecureMode(false);

        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("local");

        SecurityModeValidator validator = new SecurityModeValidator(props, env);

        assertThatNoException().isThrownBy(() -> validator.run(args));
    }

    @Test
    void noneMode_allowedInDevProfile() {
        SecurityProperties props = new SecurityProperties();
        props.setMode(SecurityMode.NONE);
        props.setAllowInsecureMode(false);

        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("dev");

        SecurityModeValidator validator = new SecurityModeValidator(props, env);

        assertThatNoException().isThrownBy(() -> validator.run(args));
    }

    @Test
    void jwtMode_failsWithoutConfiguration() {
        SecurityProperties props = new SecurityProperties();
        props.setMode(SecurityMode.JWT);

        MockEnvironment env = new MockEnvironment();
        // No JWT properties set

        SecurityModeValidator validator = new SecurityModeValidator(props, env);

        assertThatThrownBy(() -> validator.run(args))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SECURITY FAIL-CLOSED")
                .hasMessageContaining("JWT");
    }

    @Test
    void jwtMode_passesWithIssuerConfigured() {
        SecurityProperties props = new SecurityProperties();
        props.setMode(SecurityMode.JWT);

        MockEnvironment env = new MockEnvironment();
        env.setProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri", "https://issuer.example.com");

        SecurityModeValidator validator = new SecurityModeValidator(props, env);

        assertThatNoException().isThrownBy(() -> validator.run(args));
    }

    @Test
    void apiKeyMode_failsWithoutClients() {
        SecurityProperties props = new SecurityProperties();
        props.setMode(SecurityMode.API_KEY);
        props.getApiKey().setEnabled(true);
        // No clients configured

        MockEnvironment env = new MockEnvironment();

        SecurityModeValidator validator = new SecurityModeValidator(props, env);

        assertThatThrownBy(() -> validator.run(args))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SECURITY FAIL-CLOSED")
                .hasMessageContaining("API_KEY");
    }

    @Test
    void apiKeyMode_passesWithClientsConfigured() {
        SecurityProperties props = new SecurityProperties();
        props.setMode(SecurityMode.API_KEY);
        props.getApiKey().setEnabled(true);
        SecurityProperties.ApiKey.Client client = new SecurityProperties.ApiKey.Client();
        client.setKeys(List.of("key1"));
        props.getApiKey().setClients(Map.of("test-client", client));

        MockEnvironment env = new MockEnvironment();

        SecurityModeValidator validator = new SecurityModeValidator(props, env);

        assertThatNoException().isThrownBy(() -> validator.run(args));
    }
}
