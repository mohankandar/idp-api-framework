package com.idp.framework.data;

import com.idp.framework.data.redis.RedisAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies Redis beans do NOT activate when disabled.
 */
class RedisNotActivatedWhenDisabledTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(RedisAutoConfiguration.class));

    @Test
    void redisBeans_notCreated_whenRedisPropertyDisabled() {
        contextRunner
                .withPropertyValues("idp.data.redis.enabled=false")
                .run(context ->
                        assertThat(context).doesNotHaveBean(StringRedisTemplate.class));
    }

    @Test
    void redisBeans_notCreated_whenRedisPropertyNotSet() {
        contextRunner
                .run(context ->
                        assertThat(context).doesNotHaveBean(StringRedisTemplate.class));
    }

    @Test
    void redisBeans_notCreated_whenMasterSwitchDisabled() {
        contextRunner
                .withPropertyValues("idp.data.enabled=false", "idp.data.redis.enabled=true")
                .run(context ->
                        assertThat(context).doesNotHaveBean(StringRedisTemplate.class));
    }
}
