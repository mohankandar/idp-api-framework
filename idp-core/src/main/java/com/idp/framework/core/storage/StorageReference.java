package com.idp.framework.core.storage;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * Provider-neutral reference to a stored object.
 * <p>
 * This record intentionally does NOT expose provider-specific types
 * (File, Path, S3Object, etc.). The {@code provider} field is informational
 * only — used for diagnostics and routing, never for type-unsafe downcasting.
 *
 * @param bucket   the logical bucket/container name
 * @param key      the unique key within the bucket
 * @param provider informational provider name ("local", "minio", "s3")
 * @param storedAt timestamp when the object was stored
 * @param metadata user-supplied metadata from the store operation
 */
public record StorageReference(
        String bucket,
        String key,
        String provider,
        Instant storedAt,
        Map<String, String> metadata
) {
    public StorageReference {
        Objects.requireNonNull(bucket, "bucket must not be null");
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(provider, "provider must not be null");
        storedAt = (storedAt == null) ? Instant.now() : storedAt;
        metadata = (metadata == null) ? Map.of() : Map.copyOf(metadata);
    }
}
