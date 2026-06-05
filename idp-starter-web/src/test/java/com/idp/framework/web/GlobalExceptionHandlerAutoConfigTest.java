package com.idp.framework.web;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies GlobalExceptionHandler is registered through auto-configuration
 * (not via component scanning).
 */
class GlobalExceptionHandlerAutoConfigTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    IdpWebAutoConfiguration.class,
                    WebMvcAutoConfiguration.class
            ));

    @Test
    void globalExceptionHandlerIsRegisteredViaAutoConfiguration() {
        contextRunner.run(context ->
                assertThat(context).hasSingleBean(GlobalExceptionHandler.class));
    }

    @Test
    void disabledWhenWebPropertyIsFalse() {
        contextRunner
                .withPropertyValues("idp.web.enabled=false")
                .run(context ->
                        assertThat(context).doesNotHaveBean(GlobalExceptionHandler.class));
    }
}
