package com.idp.framework.test.integration;

import org.junit.jupiter.api.Tag;
import org.springframework.test.context.ActiveProfiles;

/**
 * Standard Docker-free Idp integration test base.
 *
 * <p>Services should supply datasource and other runtime-specific test settings through the
 * active {@code test} profile. The base contributes the {@code it} tag used by Failsafe.
 */
@Tag("it")
@ActiveProfiles("test")
public abstract class IdpSpringIntegrationTest {
}
