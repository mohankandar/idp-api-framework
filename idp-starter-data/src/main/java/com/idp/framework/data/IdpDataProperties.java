package com.idp.framework.data;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Idp data starter.
 * Owns all {@code Idp.data.*} properties.
 */
@ConfigurationProperties(prefix = "idp.data")
public class IdpDataProperties {

    /** Master switch. When false, IdpDataAutoConfiguration does not activate. */
    private boolean enabled = true;

    /** Redis sub-configuration. */
    private final Redis redis = new Redis();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public Redis getRedis() { return redis; }

    public static class Redis {
        /** Enable Redis beans. Only fires when class is also on classpath. */
        private boolean enabled = false;

        /** Embedded Redis for local dev. */
        private final Embedded embedded = new Embedded();

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public Embedded getEmbedded() { return embedded; }

        public static class Embedded {
            private boolean enabled = false;
            private int port = 6379;
            private boolean onlyWhenLocalProfile = true;

            public boolean isEnabled() { return enabled; }
            public void setEnabled(boolean enabled) { this.enabled = enabled; }
            public int getPort() { return port; }
            public void setPort(int port) { this.port = port; }
            public boolean isOnlyWhenLocalProfile() { return onlyWhenLocalProfile; }
            public void setOnlyWhenLocalProfile(boolean v) { this.onlyWhenLocalProfile = v; }
        }
    }
}
