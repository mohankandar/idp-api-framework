package com.idp.framework.audit;

import com.idp.framework.core.audit.AuditEventPublisher;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configuration for Idp audit event publishing.
 * <p>
 * Wires an {@link AuditEventPublisher} implementation based on {@code Idp.audit.mode}.
 * Only activates when {@code Idp.audit.enabled=true}.
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "idp.audit", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(IdpAuditProperties.class)
public class AuditAutoConfiguration {

    /**
     * Log-mode publisher: writes structured JSON to a dedicated audit logger.
     * This is the default and fully-implemented mode.
     */
    @Bean
    @ConditionalOnMissingBean(AuditEventPublisher.class)
    @ConditionalOnProperty(prefix = "idp.audit", name = "mode", havingValue = "log", matchIfMissing = true)
    public AuditEventPublisher loggingAuditEventPublisher(IdpAuditProperties properties) {
        return new LoggingAuditEventPublisher(properties);
    }

    /**
     * Fail-fast validator: ensures an AuditEventPublisher bean exists for database/event modes.
     */
    @Bean
    public ApplicationRunner auditModeValidator(IdpAuditProperties properties,
                                                ObjectProvider<AuditEventPublisher> publisherProvider) {
        return (ApplicationArguments args) -> {
            AuditMode mode = properties.getMode();
            if (mode != AuditMode.LOG && publisherProvider.getIfAvailable() == null) {
                throw new IllegalStateException(
                        "idp.audit.mode=" + mode.name().toLowerCase() +
                        " requires a custom AuditEventPublisher bean. " +
                        "Register an AuditEventPublisher bean for the '" + mode.name().toLowerCase() + "' mode.");
            }
        };
    }
}
