package com.idp.framework.storage;

/**
 * Supported storage providers.
 */
public enum StorageProvider {
    /** Local filesystem storage. */
    LOCAL,
    /** MinIO-compatible object storage (extension point). */
    MINIO,
    /** S3-compatible object storage (extension point). */
    S3
}
