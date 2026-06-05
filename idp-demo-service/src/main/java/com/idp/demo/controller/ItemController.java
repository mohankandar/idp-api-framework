package com.idp.demo.controller;

import com.idp.demo.domain.Item;
import com.idp.demo.dto.ItemDto;
import com.idp.demo.repo.ItemRepository;
import com.idp.framework.core.api.ApiResponse;
import com.idp.framework.core.api.ErrorCode;
import com.idp.framework.core.api.ErrorDetail;
import com.idp.framework.core.audit.AuditActor;
import com.idp.framework.core.audit.AuditEvent;
import com.idp.framework.core.audit.AuditEventPublisher;
import com.idp.framework.core.error.IdpException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Demonstrates: web (error handling, correlation), security (protected),
 * data (JPA), audit (event publishing), validation.
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemRepository repository;
    private final AuditEventPublisher auditPublisher;

    public ItemController(ItemRepository repository, AuditEventPublisher auditPublisher) {
        this.repository = repository;
        this.auditPublisher = auditPublisher;
    }

    @GetMapping
    public ApiResponse<List<Item>> list() {
        return ApiResponse.ok(repository.findAll());
    }

    @PostMapping
    public ApiResponse<Item> create(@RequestBody @Valid ItemDto dto) {
        Item item = repository.save(new Item(dto.name(), dto.description()));

        auditPublisher.publish(AuditEvent.success(
                AuditActor.system("demo-service"),
                "ITEM_CREATED",
                "item:" + item.getId(),
                null
        ));

        return ApiResponse.ok(item);
    }

    @GetMapping("/{id}")
    public ApiResponse<Item> get(@PathVariable UUID id) {
        Item item = repository.findById(id)
                .orElseThrow(() -> new IdpException(
                        ErrorDetail.of(ErrorCode.NOT_FOUND, "Item not found"), 404));
        return ApiResponse.ok(item);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!repository.existsById(id)) {
            throw new IdpException(ErrorDetail.of(ErrorCode.NOT_FOUND, "Item not found"), 404);
        }
        repository.deleteById(id);

        auditPublisher.publish(AuditEvent.success(
                AuditActor.system("demo-service"),
                "ITEM_DELETED",
                "item:" + id,
                null
        ));

        return ResponseEntity.noContent().build();
    }
}
