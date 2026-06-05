package com.idp.framework.security;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.*;

/**
 * Configuration properties for Idp security.
 * <p>
 * Key property: {@code Idp.security.mode} controls authentication strategy.
 * Security is fail-closed: misconfiguration causes startup failure.
 */
@ConfigurationProperties(prefix = "idp.security")
public class SecurityProperties {

    /** Master switch for all Idp security behavior. */
    private boolean enabled = true;

    /** Authentication mode: NONE, API_KEY, or JWT. Default: JWT. */
    private SecurityMode mode = SecurityMode.JWT;

    /**
     * When true, allows mode=NONE in production-like profiles (prod, production, staging).
     * Default: false. Must be explicitly set to true to bypass prod-block.
     */
    private boolean allowInsecureMode = false;

    /** JWT claim names mapping. */
    private final Claims claims = new Claims();

    /** API key configuration. */
    private final ApiKey apiKey = new ApiKey();

    /** Paths to permit without authentication (merged with framework defaults). */
    private List<String> permitPaths = new java.util.ArrayList<>();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public SecurityMode getMode() { return mode; }
    public void setMode(SecurityMode mode) { this.mode = mode; }

    public boolean isAllowInsecureMode() { return allowInsecureMode; }
    public void setAllowInsecureMode(boolean allowInsecureMode) { this.allowInsecureMode = allowInsecureMode; }

    public List<String> getPermitPaths() {
        return java.util.Collections.unmodifiableList(new java.util.ArrayList<>(permitPaths));
    }
    public void setPermitPaths(List<String> permitPaths) {
        this.permitPaths = permitPaths == null ? new java.util.ArrayList<>() : new java.util.ArrayList<>(permitPaths);
    }

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP",
            justification = "Spring @ConfigurationProperties holder intentionally exposes nested mutable property bean for binding."
    )
    public Claims getClaims() { return claims; }

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP",
            justification = "Spring @ConfigurationProperties holder intentionally exposes nested mutable property bean for binding."
    )
    public ApiKey getApiKey() { return apiKey; }

    public static class Claims {
        private String roles = "roles";
        private String scopes = "scope";
        private String networkId = "sub";
        private String firstName = "given_name";
        private String lastName = "family_name";

        public String getRoles() { return roles; }
        public void setRoles(String s) { this.roles = s; }
        public String getScopes() { return scopes; }
        public void setScopes(String s) { this.scopes = s; }
        public String getNetworkId() { return networkId; }
        public void setNetworkId(String s) { this.networkId = s; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String s) { this.firstName = s; }
        public String getLastName() { return lastName; }
        public void setLastName(String s) { this.lastName = s; }
    }

    public static class ApiKey {
        private boolean enabled = false;
        private String header = "X-API-Key";
        private Map<String, Client> clients = new LinkedHashMap<>();

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }

        public String getHeader() { return header; }
        public void setHeader(String header) { this.header = header; }

        public Map<String, Client> getClients() {
            return Collections.unmodifiableMap(new LinkedHashMap<>(clients));
        }

        public void setClients(Map<String, Client> clients) {
            this.clients = clients == null ? new LinkedHashMap<>() : new LinkedHashMap<>(clients);
        }

        public static class Client {
            private List<String> keys = new ArrayList<>();

            public List<String> getKeys() {
                return Collections.unmodifiableList(new ArrayList<>(keys));
            }

            public void setKeys(List<String> keys) {
                this.keys = keys == null ? new ArrayList<>() : new ArrayList<>(keys);
            }
        }
    }
}
