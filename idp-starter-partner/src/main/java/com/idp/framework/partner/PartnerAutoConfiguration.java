package com.idp.framework.partner;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.idp.framework.partner.auth.OAuthClientCredentialsTokenService;
import com.idp.framework.partner.config.IdpPartnerProperties;
import com.idp.framework.partner.registry.PartnerServiceRegistry;
import com.idp.framework.partner.rest.PartnerWebClientFactory;
import com.idp.framework.partner.validation.PartnerPropertiesValidator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@AutoConfiguration
@EnableConfigurationProperties(IdpPartnerProperties.class)
public class PartnerAutoConfiguration {

    @Bean
    public PartnerServiceRegistry partnerServiceRegistry(IdpPartnerProperties props) {
        return new PartnerServiceRegistry(props);
    }

    @Bean
    public PartnerPropertiesValidator partnerPropertiesValidator(IdpPartnerProperties props) {
        return new PartnerPropertiesValidator(props);
    }

    @Bean
    public OAuthClientCredentialsTokenService oauthClientCredentialsTokenService(
        PartnerServiceRegistry registry,
        WebClient.Builder builder,
        ObjectMapper objectMapper) {
        return new OAuthClientCredentialsTokenService(registry, builder, objectMapper);
    }

    @Bean
    public PartnerWebClientFactory partnerWebClientFactory(
        PartnerServiceRegistry registry,
        WebClient.Builder builder,
        OAuthClientCredentialsTokenService tokenService) {
        return new PartnerWebClientFactory(registry, builder, tokenService);
    }
}
