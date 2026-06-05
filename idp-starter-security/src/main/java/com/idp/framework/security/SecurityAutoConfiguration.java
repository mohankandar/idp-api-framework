package com.idp.framework.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.idp.framework.security.config.IdpDefaultSecurityPaths;
import com.idp.framework.security.config.IdpWebSecurityProperties;
import com.idp.framework.security.token.TokenEndpointProperties;
import com.idp.framework.security.web.IdpAccessDeniedHandler;
import com.idp.framework.security.web.IdpAuthenticationEntryPoint;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Security auto-configuration with deterministic mode-based behavior.
 * <p>
 * A single SecurityFilterChain is produced based on {@code Idp.security.mode}:
 * <ul>
 *   <li>NONE — permit all (after SecurityModeValidator allows it)</li>
 *   <li>API_KEY — require API key header</li>
 *   <li>JWT — require valid JWT bearer token</li>
 * </ul>
 */
@AutoConfiguration
@EnableConfigurationProperties({IdpWebSecurityProperties.class, SecurityProperties.class})
public class SecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(AuthenticationEntryPoint.class)
    public AuthenticationEntryPoint idpAuthenticationEntryPoint(ObjectMapper objectMapper) {
        return new IdpAuthenticationEntryPoint(objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean(AccessDeniedHandler.class)
    public AccessDeniedHandler idpAccessDeniedHandler(ObjectMapper objectMapper) {
        return new IdpAccessDeniedHandler(objectMapper);
    }

    /**
     * Single SecurityFilterChain that switches behavior based on Idp.security.mode.
     * Only created when Idp.security.enabled=true (or unset, since default is true).
     */
    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    @ConditionalOnProperty(prefix = "idp.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    public SecurityFilterChain idpSecurityFilterChain(
            HttpSecurity http,
            SecurityProperties securityProperties,
            IdpWebSecurityProperties webProps,
            ObjectProvider<JwtDecoder> jwtDecoderProvider,
            ObjectProvider<JwtAuthoritiesConverter> authoritiesConverterProvider,
            ObjectProvider<ApiKeyAuthFilter> apiKeyAuthFilterProvider,
            ObjectProvider<BearerTokenResolver> bearerTokenResolverProvider,
            AuthenticationEntryPoint authenticationEntryPoint,
            AccessDeniedHandler accessDeniedHandler
    ) throws Exception {

        SecurityMode mode = securityProperties.getMode();

        // Base configuration shared across all modes
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(h -> h.disable())
                .formLogin(f -> f.disable())
                .logout(l -> l.disable())
                .exceptionHandling(h -> h
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                );

        // Mode-specific behavior
        switch (mode) {
            case NONE -> {
                // Permit all — SecurityModeValidator ensures this is only allowed in non-prod
                http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            }
            case API_KEY -> {
                String[] permitAll = buildPermitPaths(securityProperties, webProps);
                http.authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(permitAll).permitAll()
                        .anyRequest().authenticated()
                );
                Filter apiKeyFilter = apiKeyAuthFilterProvider.getIfAvailable();
                if (apiKeyFilter != null) {
                    http.addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class);
                }
            }
            case JWT -> {
                String[] permitAll = buildPermitPaths(securityProperties, webProps);
                http.authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(permitAll).permitAll()
                        .anyRequest().authenticated()
                );

                JwtAuthoritiesConverter converter = authoritiesConverterProvider.getIfAvailable();
                JwtDecoder decoder = jwtDecoderProvider.getIfAvailable();
                BearerTokenResolver resolver = bearerTokenResolverProvider.getIfAvailable();

                if (decoder != null) {
                    var jwtConv = new org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter();
                    if (converter != null) {
                        jwtConv.setJwtGrantedAuthoritiesConverter(converter);
                    }
                    http.oauth2ResourceServer(oauth -> {
                        var jwtConfigurer = oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConv).decoder(decoder));
                        if (resolver != null) {
                            oauth.bearerTokenResolver(resolver);
                        }
                    });
                }
            }
        }

        return http.build();
    }

    /**
     * When Idp.security.enabled=false: no security at all.
     */
    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    @ConditionalOnProperty(prefix = "idp.security", name = "enabled", havingValue = "false")
    public SecurityFilterChain idpSecurityDisabledFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .httpBasic(h -> h.disable())
                .formLogin(f -> f.disable())
                .logout(l -> l.disable())
                .build();
    }

    /**
     * SecurityModeValidator: fail-closed startup validation.
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "idp.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    public SecurityModeValidator securityModeValidator(SecurityProperties properties, Environment env) {
        return new SecurityModeValidator(properties, env);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "idp.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    public java.util.function.Function<Jwt, IdpPrincipal> idpPrincipalExtractor(SecurityProperties props) {
        return jwt -> IdpPrincipal.fromJwt(jwt, props);
    }

    @Bean
    @ConditionalOnMissingBean(JwtAuthoritiesConverter.class)
    @ConditionalOnProperty(prefix = "idp.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    public JwtAuthoritiesConverter jwtAuthoritiesConverter(SecurityProperties props) {
        return new DefaultJwtAuthoritiesConverter(props);
    }

    /**
     * HMAC JwtDecoder for development token endpoint.
     * Only created when ALL conditions are met (via HmacJwtDecoderCondition):
     * 1. Idp.security.enabled=true
     * 2. Idp.security.mode=jwt
     * 3. Idp.security.token-endpoint.hmac-secret is configured
     *
     * When using issuer-uri/jwk-set-uri (OIDC), this bean is NOT created,
     * allowing Spring Boot's auto-configured JwtDecoder to take precedence.
     */
    @Bean
    @ConditionalOnBean(TokenEndpointProperties.class)
    @ConditionalOnMissingBean(JwtDecoder.class)
    @org.springframework.context.annotation.Conditional(HmacJwtDecoderCondition.class)
    public JwtDecoder idpJwtDecoder(TokenEndpointProperties props, Environment env) {
        boolean production = env.getProperty("idp.framework.production", Boolean.class, false);
        if (production) {
            throw new IllegalStateException(
                    "idp.framework.production=true: HS256/HMAC JWT is not allowed. Configure OIDC/Okta issuer.");
        }
        String hmacSecret = props.getHmacSecret();
        byte[] keyBytes = hmacSecret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("idp.security.token-endpoint.hmac-secret must be >= 32 bytes");
        }
        var key = new SecretKeySpec(keyBytes, "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    @ConditionalOnMissingBean(BearerTokenResolver.class)
    @ConditionalOnProperty(prefix = "idp.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    public BearerTokenResolver idpBearerTokenResolver(IdpWebSecurityProperties webProps) {
        List<RequestMatcher> permitMatchers = webProps.getPermitPaths().stream()
                .map(AntPathRequestMatcher::new)
                .collect(Collectors.toList());
        DefaultBearerTokenResolver delegate = new DefaultBearerTokenResolver();
        return request -> {
            for (RequestMatcher m : permitMatchers) {
                if (m.matches(request)) { return null; }
            }
            return delegate.resolve(request);
        };
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "idp.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    static class ApiKeySecurityConfiguration {
        @Bean
        @ConditionalOnMissingBean(ApiKeyAuthFilter.class)
        @ConditionalOnProperty(prefix = "idp.security.api-key", name = "enabled", havingValue = "true")
        public ApiKeyAuthFilter apiKeyAuthFilter(SecurityProperties props) {
            var f = new ApiKeyAuthFilter(props);
            f.setAuthenticationManager(authentication -> {
                var pre = (org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken) authentication;
                var authorities = org.springframework.security.core.authority.AuthorityUtils.createAuthorityList("ROLE_API");
                var authed = new org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken(
                        pre.getPrincipal(), pre.getCredentials(), authorities);
                authed.setDetails(pre.getDetails());
                return authed;
            });
            return f;
        }
    }

    private static String[] buildPermitPaths(SecurityProperties secProps, IdpWebSecurityProperties webProps) {
        return java.util.stream.Stream.of(
                IdpDefaultSecurityPaths.DEFAULT_PERMIT_ALL.stream(),
                secProps.getPermitPaths().stream(),
                webProps.getPermitPaths().stream()
        ).flatMap(s -> s).distinct().toArray(String[]::new);
    }
}
