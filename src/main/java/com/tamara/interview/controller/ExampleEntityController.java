package com.tamara.interview.controller;

import com.tamara.interview.dto.ApiResponse;
import com.tamara.interview.model.ExampleEntity;
import com.tamara.interview.service.ExampleEntityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/entities")
@RequiredArgsConstructor
@Tag(name = "Example Entity", description = "API for managing example entities")
public class ExampleEntityController {

    private final ExampleEntityService service;

    @PostMapping
    @Operation(summary = "Create a new entity", description = "Creates a new example entity")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Entity created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ApiResponse<ExampleEntity>> create(@Valid @RequestBody ExampleEntity entity) {
        log.info("POST /api/v1/entities - Creating entity: {}", entity.getName());
        ExampleEntity created = service.create(entity);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Entity created successfully", created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get entity by ID", description = "Retrieves an entity by its ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Entity found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Entity not found")
    })
    public ResponseEntity<ApiResponse<ExampleEntity>> getById(
            @Parameter(description = "Entity ID", required = true) @PathVariable @NotNull Long id) {
        log.info("GET /api/v1/entities/{}", id);
        ExampleEntity entity = service.findById(id);
        return ResponseEntity.ok(ApiResponse.success(entity));
    }

    @GetMapping
    @Operation(summary = "Get all entities", description = "Retrieves all entities")
    public ResponseEntity<ApiResponse<List<ExampleEntity>>> getAll() {
        log.info("GET /api/v1/entities");
        List<ExampleEntity> entities = service.findAll();
        return ResponseEntity.ok(ApiResponse.success(entities));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get entities by status", description = "Retrieves entities filtered by status")
    public ResponseEntity<ApiResponse<List<ExampleEntity>>> getByStatus(
            @Parameter(description = "Status filter", required = true) @PathVariable String status) {
        log.info("GET /api/v1/entities/status/{}", status);
        List<ExampleEntity> entities = service.findByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(entities));
    }

    @GetMapping("/search")
    @Operation(summary = "Search entities", description = "Searches entities by keyword")
    public ResponseEntity<ApiResponse<List<ExampleEntity>>> search(
            @Parameter(description = "Search keyword") @RequestParam(required = false) String keyword) {
        log.info("GET /api/v1/entities/search?keyword={}", keyword);
        List<ExampleEntity> entities = service.searchByKeyword(keyword);
        return ResponseEntity.ok(ApiResponse.success(entities));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update entity", description = "Updates an existing entity")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Entity updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Entity not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ApiResponse<ExampleEntity>> update(
            @Parameter(description = "Entity ID", required = true) @PathVariable @NotNull Long id,
            @Valid @RequestBody ExampleEntity entity) {
        log.info("PUT /api/v1/entities/{}", id);
        ExampleEntity updated = service.update(id, entity);
        return ResponseEntity.ok(ApiResponse.success("Entity updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete entity", description = "Deletes an entity by ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Entity deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Entity not found")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Entity ID", required = true) @PathVariable @NotNull Long id) {
        log.info("DELETE /api/v1/entities/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate entity", description = "Deactivates an entity instead of deleting it")
    public ResponseEntity<ApiResponse<ExampleEntity>> deactivate(
            @Parameter(description = "Entity ID", required = true) @PathVariable @NotNull Long id) {
        log.info("PATCH /api/v1/entities/{}/deactivate", id);
        service.deactivate(id);
        ExampleEntity entity = service.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Entity deactivated successfully", entity));
    }
}

