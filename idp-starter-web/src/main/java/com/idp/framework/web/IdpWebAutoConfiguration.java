package com.idp.framework.web;

import com.idp.framework.web.filter.CorrelationIdFilter;
import com.idp.framework.web.filter.SecurityHeadersFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;

/**
 * Auto-configuration for Idp web infrastructure.
 * <p>
 * Provides: GlobalExceptionHandler, CorrelationIdFilter, SecurityHeadersFilter.
 * <p>
 * Deferred (not yet implemented): RequestLoggingFilter, OpenAPI/Springdoc configuration.
 * These are planned for a future iteration. OpenAPI dependency is included in POM
 * for consumer convenience but no framework-level OpenAPI auto-configuration is provided yet.
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "idp.web", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(IdpWebProperties.class)
@Import(GlobalExceptionHandler.class)
public class IdpWebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "IdpCorrelationIdFilter")
    public FilterRegistrationBean<CorrelationIdFilter> idpCorrelationIdFilter() {
        var bean = new FilterRegistrationBean<>(new CorrelationIdFilter());
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        bean.addUrlPatterns("/*");
        bean.setName("IdpCorrelationIdFilter");
        return bean;
    }

    @Bean
    @ConditionalOnMissingBean(name = "IdpSecurityHeadersFilter")
    public FilterRegistrationBean<SecurityHeadersFilter> idpSecurityHeadersFilter() {
        var bean = new FilterRegistrationBean<>(new SecurityHeadersFilter());
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE + 5);
        bean.addUrlPatterns("/*");
        bean.setName("IdpSecurityHeadersFilter");
        return bean;
    }
}
