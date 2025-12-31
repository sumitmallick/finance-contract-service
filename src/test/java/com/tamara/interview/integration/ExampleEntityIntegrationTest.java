package com.tamara.interview.integration;

import com.tamara.interview.model.ExampleEntity;
import com.tamara.interview.repository.ExampleEntityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("ExampleEntityRepository Integration Tests")
class ExampleEntityIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ExampleEntityRepository repository;

    private ExampleEntity testEntity;

    @BeforeEach
    void setUp() {
        testEntity = new ExampleEntity();
        testEntity.setName("Integration Test Entity");
        testEntity.setDescription("Integration Test Description");
        testEntity.setStatus("ACTIVE");
        testEntity.setIsActive(true);
    }

    @Test
    @DisplayName("Should save and retrieve entity")
    void saveAndFind_Entity_SavedAndRetrieved() {
        // Given
        ExampleEntity saved = entityManager.persistAndFlush(testEntity);

        // When
        Optional<ExampleEntity> found = repository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Integration Test Entity");
        assertThat(found.get().getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("Should find entity by name")
    void findByName_ExistingName_ReturnsEntity() {
        // Given
        entityManager.persistAndFlush(testEntity);

        // When
        Optional<ExampleEntity> found = repository.findByName("Integration Test Entity");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Integration Test Entity");
    }

    @Test
    @DisplayName("Should return empty when entity name not found")
    void findByName_NonExistentName_ReturnsEmpty() {
        // When
        Optional<ExampleEntity> found = repository.findByName("Non Existent");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should find entities by status")
    void findByStatus_ExistingStatus_ReturnsEntities() {
        // Given
        ExampleEntity entity2 = new ExampleEntity();
        entity2.setName("Entity 2");
        entity2.setStatus("INACTIVE");
        entity2.setIsActive(false);

        entityManager.persistAndFlush(testEntity);
        entityManager.persistAndFlush(entity2);

        // When
        List<ExampleEntity> activeEntities = repository.findByStatus("ACTIVE");
        List<ExampleEntity> inactiveEntities = repository.findByStatus("INACTIVE");

        // Then
        assertThat(activeEntities).hasSize(1);
        assertThat(inactiveEntities).hasSize(1);
    }

    @Test
    @DisplayName("Should check if entity exists by name")
    void existsByName_ExistingName_ReturnsTrue() {
        // Given
        entityManager.persistAndFlush(testEntity);

        // When
        boolean exists = repository.existsByName("Integration Test Entity");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when entity name does not exist")
    void existsByName_NonExistentName_ReturnsFalse() {
        // When
        boolean exists = repository.existsByName("Non Existent");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should search entities by keyword")
    void searchByKeyword_MatchingKeyword_ReturnsMatchingEntities() {
        // Given
        ExampleEntity entity2 = new ExampleEntity();
        entity2.setName("Another Entity");
        entity2.setDescription("Different description");
        entity2.setStatus("ACTIVE");
        entity2.setIsActive(true);

        entityManager.persistAndFlush(testEntity);
        entityManager.persistAndFlush(entity2);

        // When
        List<ExampleEntity> results = repository.searchByKeyword("Integration");

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).contains("Integration");
    }

    @Test
    @DisplayName("Should count entities by status")
    void countByStatus_ExistingStatus_ReturnsCount() {
        // Given
        ExampleEntity entity2 = new ExampleEntity();
        entity2.setName("Entity 2");
        entity2.setStatus("ACTIVE");
        entity2.setIsActive(true);

        entityManager.persistAndFlush(testEntity);
        entityManager.persistAndFlush(entity2);

        // When
        long count = repository.countByStatus("ACTIVE");

        // Then
        assertThat(count).isEqualTo(2);
    }

    @Test
    @DisplayName("Should delete entity")
    void delete_ExistingEntity_RemovesEntity() {
        // Given
        ExampleEntity saved = entityManager.persistAndFlush(testEntity);
        Long id = saved.getId();

        // When
        repository.deleteById(id);

        // Then
        Optional<ExampleEntity> found = repository.findById(id);
        assertThat(found).isEmpty();
    }
}

