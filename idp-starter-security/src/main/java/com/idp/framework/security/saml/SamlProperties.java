package com.idp.framework.security.saml;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ConfigurationProperties(prefix = "idp.security.saml")
public class SamlProperties {

    /** Master toggle for SAML support. */
    private boolean enabled = false;

    /** URL patterns for the SAML filter chain. */
    private List<String> protectedPaths = new ArrayList<>(List.of("/ui/**"));

    /** Max concurrent sessions per user; -1 = unlimited. */
    private int maxSessions = -1;

    /** Semicolon-separated allowed role names; empty = accept all. */
    private String allowedRoles = "";

    /** Character to truncate networkId at; empty = no truncation. */
    private String userIdTruncateAt = "@";

    private final AttributeMapping attributeMapping = new AttributeMapping();
    private final Idp idp = new Idp();
    private final Sp sp = new Sp();
    private final Keystore keystore = new Keystore();
    private final SingleLogout singleLogout = new SingleLogout();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public List<String> getProtectedPaths() {
        return Collections.unmodifiableList(new ArrayList<>(protectedPaths));
    }
    public void setProtectedPaths(List<String> protectedPaths) {
        this.protectedPaths = protectedPaths == null ? new ArrayList<>() : new ArrayList<>(protectedPaths);
    }

    public int getMaxSessions() { return maxSessions; }
    public void setMaxSessions(int maxSessions) { this.maxSessions = maxSessions; }

    public String getAllowedRoles() { return allowedRoles; }
    public void setAllowedRoles(String allowedRoles) { this.allowedRoles = allowedRoles; }

    public String getUserIdTruncateAt() { return userIdTruncateAt; }
    public void setUserIdTruncateAt(String userIdTruncateAt) { this.userIdTruncateAt = userIdTruncateAt; }

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP",
            justification = "Spring @ConfigurationProperties holder intentionally exposes nested mutable property bean for binding."
    )
    public AttributeMapping getAttributeMapping() { return attributeMapping; }

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP",
            justification = "Spring @ConfigurationProperties holder intentionally exposes nested mutable property bean for binding."
    )
    public Idp getIdp() { return idp; }

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP",
            justification = "Spring @ConfigurationProperties holder intentionally exposes nested mutable property bean for binding."
    )
    public Sp getSp() { return sp; }

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP",
            justification = "Spring @ConfigurationProperties holder intentionally exposes nested mutable property bean for binding."
    )
    public Keystore getKeystore() { return keystore; }

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP",
            justification = "Spring @ConfigurationProperties holder intentionally exposes nested mutable property bean for binding."
    )
    public SingleLogout getSingleLogout() { return singleLogout; }

    public static class AttributeMapping {
        private String firstName = "firstName";
        private String lastName = "lastName";
        private String networkId = "wwid";
        private String email = "email";
        private String roles = "roles";
        private String applicationName = "applicationName";

        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }

        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        public String getNetworkId() { return networkId; }
        public void setNetworkId(String networkId) { this.networkId = networkId; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getRoles() { return roles; }
        public void setRoles(String roles) { this.roles = roles; }

        public String getApplicationName() { return applicationName; }
        public void setApplicationName(String applicationName) { this.applicationName = applicationName; }
    }

    public static class Idp {
        private String metadataLocation = "";
        private String metadataUri = "";

        public String getMetadataLocation() { return metadataLocation; }
        public void setMetadataLocation(String metadataLocation) { this.metadataLocation = metadataLocation; }

        public String getMetadataUri() { return metadataUri; }
        public void setMetadataUri(String metadataUri) { this.metadataUri = metadataUri; }
    }

    public static class Sp {
        private String entityId = "";

        public String getEntityId() { return entityId; }
        public void setEntityId(String entityId) { this.entityId = entityId; }
    }

    public static class Keystore {
        private String location = "";
        private String password = "";
        private String alias = "";
        private String type = "PKCS12";

        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public String getAlias() { return alias; }
        public void setAlias(String alias) { this.alias = alias; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    public static class SingleLogout {
        private boolean enabled = false;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
}
