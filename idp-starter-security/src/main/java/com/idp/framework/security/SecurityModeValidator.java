package com.idp.framework.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;

import java.util.Arrays;
import java.util.Set;

/**
 * Startup validator ensuring security configuration is fail-closed.
 * <p>
 * Registered as a bean from SecurityAutoConfiguration (not via @Component scanning).
 */
public class SecurityModeValidator implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SecurityModeValidator.class);
    private static final Set<String> PRODUCTION_PROFILES = Set.of("prod", "production", "staging");

    private final SecurityProperties properties;
    private final Environment environment;

    public SecurityModeValidator(SecurityProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        SecurityMode mode = properties.getMode();
        log.info("Idp Security mode: {} (enabled={})", mode, properties.isEnabled());

        switch (mode) {
            case NONE -> validateNoneMode();
            case JWT -> validateJwtMode();
            case API_KEY -> validateApiKeyMode();
        }
    }

    private void validateNoneMode() {
        if (isProductionLikeProfile() && !properties.isAllowInsecureMode()) {
            throw new IllegalStateException(
                    "SECURITY FAIL-CLOSED: Idp.security.mode=NONE is not allowed in production-like profiles " +
                    "(prod, production, staging) unless Idp.security.allow-insecure-mode=true is explicitly set. " +
                    "This protects against accidental deployment without authentication."
            );
        }
        if (isProductionLikeProfile() && properties.isAllowInsecureMode()) {
            log.warn("SECURITY WARNING: Idp.security.mode=NONE with allow-insecure-mode=true in production-like profile. " +
                     "This disables all authentication. Ensure this is intentional.");
        }
    }

    private void validateJwtMode() {
        String issuerUri = environment.getProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri");
        String jwkSetUri = environment.getProperty("spring.security.oauth2.resourceserver.jwt.jwk-set-uri");
        String hmacSecret = environment.getProperty("idp.security.token-endpoint.hmac-secret");

        boolean hasOidcConfig = (issuerUri != null && !issuerUri.isBlank())
                             || (jwkSetUri != null && !jwkSetUri.isBlank());
        boolean hasHmacConfig = (hmacSecret != null && !hmacSecret.isBlank());

        if (!hasOidcConfig && !hasHmacConfig) {
            throw new IllegalStateException(
                    "SECURITY FAIL-CLOSED: Idp.security.mode=JWT but no JWT validation configured. " +
                    "Configure one of: " +
                    "spring.security.oauth2.resourceserver.jwt.issuer-uri, " +
                    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri, or " +
                    "idp.security.token-endpoint.hmac-secret"
            );
        }
    }

    private void validateApiKeyMode() {
        var apiKey = properties.getApiKey();
        if (!apiKey.isEnabled()) {
            throw new IllegalStateException(
                    "SECURITY FAIL-CLOSED: Idp.security.mode=API_KEY but Idp.security.api-key.enabled=false. " +
                    "Set Idp.security.api-key.enabled=true and configure at least one client."
            );
        }
        if (apiKey.getClients().isEmpty()) {
            throw new IllegalStateException(
                    "SECURITY FAIL-CLOSED: Idp.security.mode=API_KEY but no clients configured. " +
                    "Configure at least one client under Idp.security.api-key.clients.*"
            );
        }
    }

    private boolean isProductionLikeProfile() {
        return Arrays.stream(environment.getActiveProfiles())
                .anyMatch(p -> PRODUCTION_PROFILES.contains(p.toLowerCase()));
    }
}
