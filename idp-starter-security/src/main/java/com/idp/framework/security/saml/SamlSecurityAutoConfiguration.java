package com.idp.framework.security.saml;

import com.idp.framework.security.SecurityAutoConfiguration;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.saml2.core.Saml2X509Credential;
import org.springframework.security.saml2.provider.service.registration.InMemoryRelyingPartyRegistrationRepository;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistration;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrationRepository;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrations;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * Auto-configuration for SAML 2.0 Service Provider authentication.
 *
 * <p>Activates only when the SAML2 library is on the classpath and the property
 * {@code Idp.security.saml.enabled=true} is set. Registers a separate session-based
 * {@link SecurityFilterChain} for browser SSO via Okta while the existing stateless
 * JWT/API Key chain remains untouched.
 */
@AutoConfiguration(after = SecurityAutoConfiguration.class)
@ConditionalOnClass(name = "org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrationRepository")
@ConditionalOnProperty(prefix = "idp.security.saml", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(SamlProperties.class)
public class SamlSecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(RelyingPartyRegistrationRepository.class)
    public RelyingPartyRegistrationRepository relyingPartyRegistrationRepository(
            SamlProperties samlProps, ResourceLoader resourceLoader) {

        // IdP metadata source: prefer local over remote
        String metadataLocation;
        if (StringUtils.hasText(samlProps.getIdp().getMetadataLocation())) {
            metadataLocation = samlProps.getIdp().getMetadataLocation();
        } else {
            metadataLocation = samlProps.getIdp().getMetadataUri();
        }

        RelyingPartyRegistration.Builder builder = RelyingPartyRegistrations
                .fromMetadataLocation(metadataLocation)
                .registrationId("okta");

        // SP entity ID
        if (StringUtils.hasText(samlProps.getSp().getEntityId())) {
            builder.entityId(samlProps.getSp().getEntityId());
        }

        // SP signing/decryption credentials from keystore
        if (StringUtils.hasText(samlProps.getKeystore().getLocation())) {
            Saml2X509Credential signingCredential = loadKeystoreCredential(samlProps.getKeystore(), resourceLoader);
            builder.signingX509Credentials(c -> c.add(signingCredential));
            builder.decryptionX509Credentials(c -> c.add(signingCredential));
        }

        RelyingPartyRegistration registration = builder.build();
        return new InMemoryRelyingPartyRegistrationRepository(registration);
    }

    @Bean
    @Order(90)
    public SecurityFilterChain samlSecurityFilterChain(
            HttpSecurity http,
            SamlProperties samlProps,
            AuthenticationEntryPoint authenticationEntryPoint,
            AccessDeniedHandler accessDeniedHandler) throws Exception {

        String[] paths = samlProps.getProtectedPaths().toArray(String[]::new);

        http
                .securityMatcher(paths)
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(h -> h
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .saml2Login(Customizer.withDefaults());

        // Configure logout
        if (samlProps.getSingleLogout().isEnabled()) {
            http.saml2Logout(Customizer.withDefaults());
        } else {
            http.logout(logout -> logout
                    .logoutUrl("/logout")
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID")
            );
        }

        // Session concurrency limit
        if (samlProps.getMaxSessions() > 0) {
            http.sessionManagement(sm -> sm
                    .maximumSessions(samlProps.getMaxSessions())
            );
        }

        return http.build();
    }

    @Bean
    public IdpSamlAuthenticationConverter idpSamlAuthenticationConverter(SamlProperties samlProps) {
        return new IdpSamlAuthenticationConverter(samlProps);
    }

    @Bean
    public SmartInitializingSingleton samlStartupValidator(SamlProperties samlProps, ResourceLoader resourceLoader) {
        return () -> {
            // Validate IdP metadata is configured
            if (!StringUtils.hasText(samlProps.getIdp().getMetadataLocation())
                    && !StringUtils.hasText(samlProps.getIdp().getMetadataUri())) {
                throw new IllegalStateException(
                        "idp.security.saml.enabled=true but no IdP metadata configured. " +
                                "Set Idp.security.saml.idp.metadata-location or Idp.security.saml.idp.metadata-uri.");
            }

            // Validate keystore location is resolvable (if configured)
            if (StringUtils.hasText(samlProps.getKeystore().getLocation())) {
                Resource resource = resourceLoader.getResource(samlProps.getKeystore().getLocation());
                if (!resource.exists()) {
                    throw new IllegalStateException(
                            "idp.security.saml.keystore.location '" +
                                    samlProps.getKeystore().getLocation() +
                                    "' cannot be resolved. Verify the file exists at the specified path.");
                }
            }
        };
    }

    private Saml2X509Credential loadKeystoreCredential(SamlProperties.Keystore keystoreProps, ResourceLoader resourceLoader) {
        try {
            Resource resource = resourceLoader.getResource(keystoreProps.getLocation());
            KeyStore keyStore = KeyStore.getInstance(keystoreProps.getType());
            try (InputStream is = resource.getInputStream()) {
                keyStore.load(is, keystoreProps.getPassword().toCharArray());
            }

            String alias = keystoreProps.getAlias();
            PrivateKey privateKey = (PrivateKey) keyStore.getKey(alias, keystoreProps.getPassword().toCharArray());
            X509Certificate certificate = (X509Certificate) keyStore.getCertificate(alias);

            return Saml2X509Credential.signing(privateKey, certificate);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to load SAML SP credentials from keystore at '" +
                            keystoreProps.getLocation() + "': " + e.getMessage(), e);
        }
    }
}
