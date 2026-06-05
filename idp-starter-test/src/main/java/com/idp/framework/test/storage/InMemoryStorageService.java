package com.idp.framework.test.storage;

import com.idp.framework.core.storage.StorageReference;
import com.idp.framework.core.storage.StorageService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory test double for {@link StorageService}.
 * <p>
 * Stores content as byte arrays in a ConcurrentHashMap. Suitable for unit tests.
 */
public class InMemoryStorageService implements StorageService {

    private final Map<String, byte[]> storage = new ConcurrentHashMap<>();

    @Override
    public StorageReference store(String bucket, String key, InputStream content, Map<String, String> metadata) {
        String path = bucket + "/" + key;
        try {
            storage.put(path, content.readAllBytes());
        } catch (IOException e) {
            throw new RuntimeException("Failed to read content for in-memory storage", e);
        }
        return new StorageReference(bucket, key, "memory", Instant.now(),
                metadata != null ? metadata : Map.of());
    }

    @Override
    public InputStream retrieve(StorageReference ref) {
        String path = ref.bucket() + "/" + ref.key();
        byte[] data = storage.get(path);
        if (data == null) {
            throw new IllegalArgumentException("Object not found: " + path);
        }
        return new ByteArrayInputStream(data);
    }

    @Override
    public void delete(StorageReference ref) {
        storage.remove(ref.bucket() + "/" + ref.key());
    }

    @Override
    public boolean exists(StorageReference ref) {
        return storage.containsKey(ref.bucket() + "/" + ref.key());
    }

    /** Get the number of stored objects. */
    public int size() {
        return storage.size();
    }

    /** Clear all stored objects. */
    public void clear() {
        storage.clear();
    }
}
