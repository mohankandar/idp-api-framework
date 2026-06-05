package com.idp.framework.data;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * Data auto-configuration. Only activates when Idp.data.enabled=true (default).
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "idp.data", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(IdpDataProperties.class)
public class IdpDataAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JdbcTemplate idpJdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
