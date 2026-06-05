package com.idp.framework.storage.local;

import com.idp.framework.core.storage.StorageReference;
import com.idp.framework.core.storage.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;

/**
 * Local filesystem implementation of {@link StorageService}.
 * <p>
 * Stores files at {@code basePath/bucket/key}. Includes path traversal protection
 * to prevent callers from escaping the configured base directory.
 */
public class LocalStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalStorageService.class);

    private final Path basePath;

    public LocalStorageService(String basePath) {
        this.basePath = Path.of(basePath).toAbsolutePath().normalize();
        log.info("LocalStorageService initialized with basePath: {}", this.basePath);
    }

    @Override
    public StorageReference store(String bucket, String key, InputStream content, Map<String, String> metadata) {
        Path target = resolveAndValidate(bucket, key);

        try {
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (OutputStream out = Files.newOutputStream(target)) {
                content.transferTo(out);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store object: bucket=" + bucket + ", key=" + key, e);
        }

        return new StorageReference(bucket, key, "local", Instant.now(),
                metadata != null ? metadata : Map.of());
    }

    @Override
    public InputStream retrieve(StorageReference ref) {
        Path target = resolveAndValidate(ref.bucket(), ref.key());

        if (!Files.exists(target)) {
            throw new IllegalArgumentException("Storage object not found: bucket=" + ref.bucket() + ", key=" + ref.key());
        }

        try {
            return Files.newInputStream(target);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to retrieve object: " + ref, e);
        }
    }

    @Override
    public void delete(StorageReference ref) {
        Path target = resolveAndValidate(ref.bucket(), ref.key());

        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to delete object: " + ref, e);
        }
    }

    @Override
    public boolean exists(StorageReference ref) {
        Path target = resolveAndValidate(ref.bucket(), ref.key());
        return Files.exists(target);
    }

    /**
     * Resolve bucket + key to an absolute path within basePath.
     * Validates against path traversal attacks.
     *
     * @throws IllegalArgumentException if the resolved path escapes basePath
     */
    private Path resolveAndValidate(String bucket, String key) {
        if (bucket == null || bucket.isBlank()) {
            throw new IllegalArgumentException("Storage bucket must not be null or blank");
        }
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Storage key must not be null or blank");
        }

        // Reject null bytes
        if (bucket.indexOf('\0') >= 0 || key.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Storage path contains null byte: bucket=" + bucket + ", key=" + key);
        }

        // Reject absolute paths
        if (bucket.startsWith("/") || bucket.startsWith("\\") || key.startsWith("/") || key.startsWith("\\")) {
            throw new IllegalArgumentException("Storage path must not be absolute: bucket=" + bucket + ", key=" + key);
        }

        // Resolve and normalize
        Path resolved = basePath.resolve(bucket).resolve(key).normalize();

        // Verify resolved path is within basePath (prevent traversal escape)
        if (!resolved.startsWith(basePath)) {
            throw new IllegalArgumentException(
                    "Storage path escapes base directory: bucket=" + bucket + ", key=" + key);
        }

        return resolved;
    }
}
