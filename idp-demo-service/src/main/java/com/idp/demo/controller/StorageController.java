package com.idp.demo.controller;

import com.idp.framework.core.api.ApiResponse;
import com.idp.framework.core.storage.StorageReference;
import com.idp.framework.core.storage.StorageService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Demonstrates: storage (local provider).
 * Only active when StorageService bean is present (Idp.storage.enabled=true).
 */
@RestController
@RequestMapping("/api/storage")
@ConditionalOnBean(StorageService.class)
public class StorageController {

    private final StorageService storageService;

    public StorageController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping("/upload")
    public ApiResponse<StorageReference> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "bucket", defaultValue = "demo") String bucket) throws IOException {

        StorageReference ref = storageService.store(
                bucket,
                file.getOriginalFilename(),
                file.getInputStream(),
                Map.of("contentType", file.getContentType() != null ? file.getContentType() : "application/octet-stream")
        );
        return ApiResponse.ok(ref);
    }

    @GetMapping("/download/{bucket}/{key}")
    public ResponseEntity<InputStreamResource> download(
            @PathVariable String bucket,
            @PathVariable String key) {

        StorageReference ref = new StorageReference(bucket, key, "local", null, Map.of());
        InputStream stream = storageService.retrieve(ref);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + key + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(stream));
    }
}
