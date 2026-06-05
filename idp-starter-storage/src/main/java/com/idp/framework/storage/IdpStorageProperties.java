package com.idp.framework.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Idp storage.
 * <p>
 * This starter owns all {@code Idp.storage.*} properties.
 */
@ConfigurationProperties(prefix = "idp.storage")
public class IdpStorageProperties {

    /** Master switch for storage auto-configuration. Default: false. */
    private boolean enabled = false;

    /** Storage provider: local, minio, s3. Default: local. */
    private StorageProvider provider = StorageProvider.LOCAL;

    /** Local filesystem provider configuration. */
    private final Local local = new Local();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public StorageProvider getProvider() { return provider; }
    public void setProvider(StorageProvider provider) { this.provider = provider; }

    public Local getLocal() { return local; }

    public static class Local {
        /** Base directory for local file storage. */
        private String basePath = "./storage";

        public String getBasePath() { return basePath; }
        public void setBasePath(String basePath) { this.basePath = basePath; }
    }
}
