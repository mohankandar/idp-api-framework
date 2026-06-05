package com.idp.framework.storage;

import com.idp.framework.core.storage.StorageService;
import com.idp.framework.storage.local.LocalStorageService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configuration for Idp storage.
 * Only activates when {@code Idp.storage.enabled=true}.
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "idp.storage", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(IdpStorageProperties.class)
public class StorageAutoConfiguration {

    /**
     * Local filesystem storage provider.
     * Active when provider=local (default).
     */
    @Bean
    @ConditionalOnMissingBean(StorageService.class)
    @ConditionalOnProperty(prefix = "idp.storage", name = "provider", havingValue = "local", matchIfMissing = true)
    public StorageService localStorageService(IdpStorageProperties properties) {
        return new LocalStorageService(properties.getLocal().getBasePath());
    }

    /**
     * Fail-fast validator: ensures a StorageService bean exists for non-local providers.
     */
    @Bean
    public ApplicationRunner storageProviderValidator(IdpStorageProperties properties,
                                                      ObjectProvider<StorageService> storageServiceProvider) {
        return (ApplicationArguments args) -> {
            StorageProvider provider = properties.getProvider();
            if (provider != StorageProvider.LOCAL && storageServiceProvider.getIfAvailable() == null) {
                throw new IllegalStateException(
                        "idp.storage.provider=" + provider.name().toLowerCase() +
                        " requires a custom StorageService bean or provider implementation. " +
                        "Register a StorageService bean for the '" + provider.name().toLowerCase() + "' provider.");
            }
        };
    }
}
