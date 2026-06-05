package com.idp.framework.security;

import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

/**
 * Custom condition: HMAC JwtDecoder should only be created when ALL of:
 * 1. Idp.security.enabled=true (or unset)
 * 2. Idp.security.mode=jwt (case-insensitive)
 * 3. Idp.security.token-endpoint.hmac-secret has text (not blank)
 */
class HmacJwtDecoderCondition extends SpringBootCondition {

    @Override
    public ConditionOutcome getMatchOutcome(ConditionContext context, AnnotatedTypeMetadata metadata) {
        var env = context.getEnvironment();

        String enabled = env.getProperty("idp.security.enabled", "true");
        if ("false".equalsIgnoreCase(enabled)) {
            return ConditionOutcome.noMatch("idp.security.enabled=false");
        }

        String mode = env.getProperty("idp.security.mode", "jwt");
        if (!"jwt".equalsIgnoreCase(mode)) {
            return ConditionOutcome.noMatch("idp.security.mode=" + mode + " (not jwt)");
        }

        String hmacSecret = env.getProperty("idp.security.token-endpoint.hmac-secret");
        if (!StringUtils.hasText(hmacSecret)) {
            return ConditionOutcome.noMatch("idp.security.token-endpoint.hmac-secret is not configured");
        }

        return ConditionOutcome.match("mode=jwt and hmac-secret is configured");
    }
}
