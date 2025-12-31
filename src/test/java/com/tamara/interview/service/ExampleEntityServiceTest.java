package com.tamara.interview.service;

import com.tamara.interview.exception.BusinessException;
import com.tamara.interview.exception.ResourceNotFoundException;
import com.tamara.interview.model.ExampleEntity;
import com.tamara.interview.repository.ExampleEntityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExampleEntityService Unit Tests")
class ExampleEntityServiceTest {

    @Mock
    private ExampleEntityRepository repository;

    @InjectMocks
    private ExampleEntityService service;

    private ExampleEntity testEntity;

    @BeforeEach
    void setUp() {
        testEntity = new ExampleEntity();
        testEntity.setId(1L);
        testEntity.setName("Test Entity");
        testEntity.setDescription("Test Description");
        testEntity.setStatus("ACTIVE");
        testEntity.setIsActive(true);
    }

    @Test
    @DisplayName("Should create entity successfully when valid data provided")
    void create_ValidEntity_ReturnsCreatedEntity() {
        // Given
        when(repository.existsByName(anyString())).thenReturn(false);
        when(repository.save(any(ExampleEntity.class))).thenReturn(testEntity);

        // When
        ExampleEntity result = service.create(testEntity);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Entity");
        assertThat(result.getStatus()).isEqualTo("ACTIVE");
        assertThat(result.getIsActive()).isTrue();
        verify(repository).existsByName("Test Entity");
        verify(repository).save(any(ExampleEntity.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when entity name is null")
    void create_NullName_ThrowsBusinessException() {
        // Given
        testEntity.setName(null);

        // When & Then
        assertThatThrownBy(() -> service.create(testEntity))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Entity name cannot be null or empty");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessException when entity name is empty")
    void create_EmptyName_ThrowsBusinessException() {
        // Given
        testEntity.setName("   ");

        // When & Then
        assertThatThrownBy(() -> service.create(testEntity))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Entity name cannot be null or empty");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessException when duplicate name exists")
    void create_DuplicateName_ThrowsBusinessException() {
        // Given
        when(repository.existsByName(anyString())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(testEntity))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists")
                .hasFieldOrPropertyWithValue("errorCode", "DUPLICATE_NAME");
        verify(repository).existsByName("Test Entity");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Should set default status and isActive when not provided")
    void create_DefaultValues_SetsDefaults() {
        // Given
        testEntity.setStatus(null);
        testEntity.setIsActive(null);
        when(repository.existsByName(anyString())).thenReturn(false);
        when(repository.save(any(ExampleEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ExampleEntity result = service.create(testEntity);

        // Then
        assertThat(result.getStatus()).isEqualTo("ACTIVE");
        assertThat(result.getIsActive()).isTrue();
    }

    @Test
    @DisplayName("Should find entity by id successfully")
    void findById_ValidId_ReturnsEntity() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.of(testEntity));

        // When
        ExampleEntity result = service.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Entity");
        verify(repository).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when entity not found")
    void findById_NonExistentId_ThrowsResourceNotFoundException() {
        // Given
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
        verify(repository).findById(999L);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when id is null")
    void findById_NullId_ThrowsIllegalArgumentException() {
        // When & Then
        assertThatThrownBy(() -> service.findById(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive number");
        verify(repository, never()).findById(any());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when id is zero or negative")
    void findById_InvalidId_ThrowsIllegalArgumentException() {
        // When & Then
        assertThatThrownBy(() -> service.findById(0L))
                .isInstanceOf(IllegalArgumentException.class);
        
        assertThatThrownBy(() -> service.findById(-1L))
                .isInstanceOf(IllegalArgumentException.class);
        
        verify(repository, never()).findById(any());
    }

    @Test
    @DisplayName("Should return all entities")
    void findAll_ReturnsAllEntities() {
        // Given
        List<ExampleEntity> entities = Arrays.asList(testEntity, testEntity);
        when(repository.findAll()).thenReturn(entities);

        // When
        List<ExampleEntity> result = service.findAll();

        // Then
        assertThat(result).hasSize(2);
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Should find entities by status")
    void findByStatus_ValidStatus_ReturnsFilteredEntities() {
        // Given
        List<ExampleEntity> entities = Arrays.asList(testEntity);
        when(repository.findByStatus("ACTIVE")).thenReturn(entities);

        // When
        List<ExampleEntity> result = service.findByStatus("ACTIVE");

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo("ACTIVE");
        verify(repository).findByStatus("ACTIVE");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when status is null")
    void findByStatus_NullStatus_ThrowsIllegalArgumentException() {
        // When & Then
        assertThatThrownBy(() -> service.findByStatus(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Status cannot be null or empty");
        verify(repository, never()).findByStatus(any());
    }

    @Test
    @DisplayName("Should search entities by keyword")
    void searchByKeyword_ValidKeyword_ReturnsMatchingEntities() {
        // Given
        List<ExampleEntity> entities = Arrays.asList(testEntity);
        when(repository.searchByKeyword("Test")).thenReturn(entities);

        // When
        List<ExampleEntity> result = service.searchByKeyword("Test");

        // Then
        assertThat(result).hasSize(1);
        verify(repository).searchByKeyword("Test");
    }

    @Test
    @DisplayName("Should return all entities when keyword is null or empty")
    void searchByKeyword_NullOrEmptyKeyword_ReturnsAllEntities() {
        // Given
        List<ExampleEntity> entities = Arrays.asList(testEntity);
        when(repository.findAll()).thenReturn(entities);

        // When
        List<ExampleEntity> result1 = service.searchByKeyword(null);
        List<ExampleEntity> result2 = service.searchByKeyword("   ");

        // Then
        assertThat(result1).hasSize(1);
        assertThat(result2).hasSize(1);
        verify(repository, times(2)).findAll();
    }

    @Test
    @DisplayName("Should update entity successfully")
    void update_ValidData_ReturnsUpdatedEntity() {
        // Given
        ExampleEntity updatedData = new ExampleEntity();
        updatedData.setName("Updated Name");
        updatedData.setDescription("Updated Description");
        
        when(repository.findById(1L)).thenReturn(Optional.of(testEntity));
        when(repository.existsByName("Updated Name")).thenReturn(false);
        when(repository.save(any(ExampleEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ExampleEntity result = service.update(1L, updatedData);

        // Then
        assertThat(result.getName()).isEqualTo("Updated Name");
        assertThat(result.getDescription()).isEqualTo("Updated Description");
        verify(repository).findById(1L);
        verify(repository).save(any(ExampleEntity.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent entity")
    void update_NonExistentId_ThrowsResourceNotFoundException() {
        // Given
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(999L, testEntity))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessException when updating to duplicate name")
    void update_DuplicateName_ThrowsBusinessException() {
        // Given
        ExampleEntity updatedData = new ExampleEntity();
        updatedData.setName("Duplicate Name");
        
        when(repository.findById(1L)).thenReturn(Optional.of(testEntity));
        when(repository.existsByName("Duplicate Name")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.update(1L, updatedData))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Should delete entity successfully")
    void delete_ValidId_DeletesEntity() {
        // Given
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        // When
        service.delete(1L);

        // Then
        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent entity")
    void delete_NonExistentId_ThrowsResourceNotFoundException() {
        // Given
        when(repository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should deactivate entity successfully")
    void deactivate_ValidId_DeactivatesEntity() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(ExampleEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.deactivate(1L);

        // Then
        assertThat(testEntity.getIsActive()).isFalse();
        assertThat(testEntity.getStatus()).isEqualTo("INACTIVE");
        verify(repository).findById(1L);
        verify(repository).save(testEntity);
    }
}

