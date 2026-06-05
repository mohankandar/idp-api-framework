package com.idp.framework.storage.local;

import com.idp.framework.core.storage.StorageReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifies LocalStorageService store/retrieve/delete and path traversal protection.
 */
class LocalStorageServiceTest {

    @TempDir
    Path tempDir;

    private LocalStorageService storage;

    @BeforeEach
    void setUp() {
        storage = new LocalStorageService(tempDir.toString());
    }

    @Test
    void storeAndRetrieve() throws Exception {
        byte[] content = "hello world".getBytes(StandardCharsets.UTF_8);
        StorageReference ref = storage.store("bucket", "test.txt",
                new ByteArrayInputStream(content), Map.of("type", "text"));

        assertThat(ref.bucket()).isEqualTo("bucket");
        assertThat(ref.key()).isEqualTo("test.txt");
        assertThat(ref.provider()).isEqualTo("local");

        try (InputStream retrieved = storage.retrieve(ref)) {
            assertThat(new String(retrieved.readAllBytes(), StandardCharsets.UTF_8))
                    .isEqualTo("hello world");
        }
    }

    @Test
    void delete() {
        byte[] content = "data".getBytes(StandardCharsets.UTF_8);
        StorageReference ref = storage.store("bucket", "file.dat",
                new ByteArrayInputStream(content), Map.of());

        assertThat(storage.exists(ref)).isTrue();
        storage.delete(ref);
        assertThat(storage.exists(ref)).isFalse();
    }

    @Test
    void pathTraversal_rejected() {
        assertThatThrownBy(() ->
                storage.store("bucket", "../../etc/passwd",
                        new ByteArrayInputStream(new byte[0]), Map.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("escapes base directory");
    }

    @Test
    void absolutePath_rejected() {
        assertThatThrownBy(() ->
                storage.store("/etc", "passwd",
                        new ByteArrayInputStream(new byte[0]), Map.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be absolute");
    }
}
