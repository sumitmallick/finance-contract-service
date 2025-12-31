package com.tamara.interview.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tamara.interview.model.ExampleEntity;
import com.tamara.interview.service.ExampleEntityService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExampleEntityController.class)
@DisplayName("ExampleEntityController Unit Tests")
class ExampleEntityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExampleEntityService service;

    @Autowired
    private ObjectMapper objectMapper;

    private ExampleEntity createTestEntity() {
        ExampleEntity entity = new ExampleEntity();
        entity.setId(1L);
        entity.setName("Test Entity");
        entity.setDescription("Test Description");
        entity.setStatus("ACTIVE");
        entity.setIsActive(true);
        return entity;
    }

    @Test
    @DisplayName("POST /api/v1/entities - Should create entity successfully")
    void create_ValidEntity_ReturnsCreated() throws Exception {
        // Given
        ExampleEntity entity = createTestEntity();
        entity.setId(null);
        when(service.create(any(ExampleEntity.class))).thenReturn(entity);

        // When & Then
        mockMvc.perform(post("/api/v1/entities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entity)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Entity created successfully"))
                .andExpect(jsonPath("$.data.name").value("Test Entity"));

        verify(service).create(any(ExampleEntity.class));
    }

    @Test
    @DisplayName("POST /api/v1/entities - Should return 400 when validation fails")
    void create_InvalidEntity_ReturnsBadRequest() throws Exception {
        // Given
        ExampleEntity entity = new ExampleEntity();
        entity.setName(""); // Invalid: empty name

        // When & Then
        mockMvc.perform(post("/api/v1/entities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entity)))
                .andExpect(status().isBadRequest());

        verify(service, never()).create(any());
    }

    @Test
    @DisplayName("GET /api/v1/entities/{id} - Should return entity successfully")
    void getById_ValidId_ReturnsEntity() throws Exception {
        // Given
        ExampleEntity entity = createTestEntity();
        when(service.findById(1L)).thenReturn(entity);

        // When & Then
        mockMvc.perform(get("/api/v1/entities/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Test Entity"));

        verify(service).findById(1L);
    }

    @Test
    @DisplayName("GET /api/v1/entities/{id} - Should return 404 when entity not found")
    void getById_NonExistentId_ReturnsNotFound() throws Exception {
        // Given
        when(service.findById(999L))
                .thenThrow(new com.tamara.interview.exception.ResourceNotFoundException("ExampleEntity", 999L));

        // When & Then
        mockMvc.perform(get("/api/v1/entities/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Resource Not Found"));

        verify(service).findById(999L);
    }

    @Test
    @DisplayName("GET /api/v1/entities - Should return all entities")
    void getAll_ReturnsAllEntities() throws Exception {
        // Given
        List<ExampleEntity> entities = Arrays.asList(createTestEntity(), createTestEntity());
        when(service.findAll()).thenReturn(entities);

        // When & Then
        mockMvc.perform(get("/api/v1/entities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2));

        verify(service).findAll();
    }

    @Test
    @DisplayName("GET /api/v1/entities/status/{status} - Should return filtered entities")
    void getByStatus_ValidStatus_ReturnsFilteredEntities() throws Exception {
        // Given
        List<ExampleEntity> entities = Arrays.asList(createTestEntity());
        when(service.findByStatus("ACTIVE")).thenReturn(entities);

        // When & Then
        mockMvc.perform(get("/api/v1/entities/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1));

        verify(service).findByStatus("ACTIVE");
    }

    @Test
    @DisplayName("GET /api/v1/entities/search?keyword=test - Should return search results")
    void search_ValidKeyword_ReturnsSearchResults() throws Exception {
        // Given
        List<ExampleEntity> entities = Arrays.asList(createTestEntity());
        when(service.searchByKeyword("test")).thenReturn(entities);

        // When & Then
        mockMvc.perform(get("/api/v1/entities/search")
                        .param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());

        verify(service).searchByKeyword("test");
    }

    @Test
    @DisplayName("PUT /api/v1/entities/{id} - Should update entity successfully")
    void update_ValidData_ReturnsUpdatedEntity() throws Exception {
        // Given
        ExampleEntity entity = createTestEntity();
        entity.setName("Updated Name");
        when(service.update(anyLong(), any(ExampleEntity.class))).thenReturn(entity);

        // When & Then
        mockMvc.perform(put("/api/v1/entities/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entity)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Entity updated successfully"))
                .andExpect(jsonPath("$.data.name").value("Updated Name"));

        verify(service).update(eq(1L), any(ExampleEntity.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/entities/{id} - Should delete entity successfully")
    void delete_ValidId_ReturnsNoContent() throws Exception {
        // Given
        doNothing().when(service).delete(1L);

        // When & Then
        mockMvc.perform(delete("/api/v1/entities/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    @DisplayName("PATCH /api/v1/entities/{id}/deactivate - Should deactivate entity successfully")
    void deactivate_ValidId_ReturnsDeactivatedEntity() throws Exception {
        // Given
        ExampleEntity entity = createTestEntity();
        entity.setIsActive(false);
        entity.setStatus("INACTIVE");
        
        doNothing().when(service).deactivate(1L);
        when(service.findById(1L)).thenReturn(entity);

        // When & Then
        mockMvc.perform(patch("/api/v1/entities/1/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Entity deactivated successfully"));

        verify(service).deactivate(1L);
        verify(service).findById(1L);
    }
}

