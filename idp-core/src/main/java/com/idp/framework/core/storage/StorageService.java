package com.idp.framework.core.storage;

import java.io.InputStream;
import java.util.Map;

/**
 * Provider-neutral storage service contract.
 * <p>
 * Implementations are provided by idp-starter-storage for local, MinIO, or S3 providers.
 * The public API intentionally avoids exposing provider-specific types (File, S3Object,
 * MinioClient, MultipartFile, etc.).
 */
public interface StorageService {

    /**
     * Store content in the given bucket with the given key.
     *
     * @param bucket   logical grouping (e.g., "uploads", "documents")
     * @param key      unique identifier within the bucket (e.g., "2024/report.pdf")
     * @param content  input stream of content to store
     * @param metadata optional metadata key-value pairs
     * @return a provider-neutral reference to the stored object
     */
    StorageReference store(String bucket, String key, InputStream content, Map<String, String> metadata);

    /**
     * Retrieve stored content as an input stream.
     *
     * @param ref reference returned from a previous {@link #store} call
     * @return input stream for reading the stored content
     * @throws IllegalArgumentException if the reference does not exist
     */
    InputStream retrieve(StorageReference ref);

    /**
     * Delete stored content.
     *
     * @param ref reference to the stored object
     */
    void delete(StorageReference ref);

    /**
     * Check if a stored object exists.
     *
     * @param ref reference to check
     * @return true if the object exists, false otherwise
     */
    boolean exists(StorageReference ref);
}
