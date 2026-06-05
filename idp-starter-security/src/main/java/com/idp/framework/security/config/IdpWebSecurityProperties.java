package com.idp.framework.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Legacy/secondary permit-path configuration.
 * <p>
 * <b>Preferred property:</b> {@code Idp.security.permit-paths}
 * <p>
 * This class reads from {@code Idp.security.web.permit-paths} for backward compatibility.
 * Both sources are merged. New applications should use {@code Idp.security.permit-paths}.
 */
@ConfigurationProperties(prefix = "idp.security.web")
public class IdpWebSecurityProperties {

    /**
     * Legacy secondary permit-paths. Prefer Idp.security.permit-paths instead.
     */
    private List<String> permitPaths = new ArrayList<>();

    public List<String> getPermitPaths() {
        return Collections.unmodifiableList(new ArrayList<>(permitPaths));
    }

    public void setPermitPaths(List<String> permitPaths) {
        this.permitPaths = permitPaths == null ? new ArrayList<>() : new ArrayList<>(permitPaths);
    }
}
