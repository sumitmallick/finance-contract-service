package com.tamara.interview.repository.impl;

import com.tamara.interview.model.ExampleEntity;
import com.tamara.interview.repository.ExampleEntityRepository;
import com.tamara.interview.storage.JsonStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class JsonExampleEntityRepository implements ExampleEntityRepository {

    private static final String FILE_NAME = "example_entities.json";
    private final JsonStorageService storageService;
    private final AtomicLong idGenerator = new AtomicLong(1);

    public JsonExampleEntityRepository(JsonStorageService storageService) {
        this.storageService = storageService;
        initializeIdGenerator();
    }

    private void initializeIdGenerator() {
        List<ExampleEntity> all = findAllAsList();
        if (!all.isEmpty()) {
            long maxId = all.stream()
                    .mapToLong(e -> e.getId() != null ? e.getId() : 0)
                    .max()
                    .orElse(0);
            idGenerator.set(maxId + 1);
        }
    }

    @Override
    public Optional<ExampleEntity> findByName(String name) {
        return findAllAsList().stream()
                .filter(e -> name.equals(e.getName()))
                .findFirst();
    }

    @Override
    public List<ExampleEntity> findByStatus(String status) {
        return findAllAsList().stream()
                .filter(e -> status.equals(e.getStatus()))
                .collect(Collectors.toList());
    }

    @Override
    public List<ExampleEntity> findByIsActiveTrue() {
        return findAllAsList().stream()
                .filter(e -> Boolean.TRUE.equals(e.getIsActive()))
                .collect(Collectors.toList());
    }

    @Override
    public List<ExampleEntity> searchByKeyword(String keyword) {
        String lowerKeyword = keyword.toLowerCase();
        return findAllAsList().stream()
                .filter(e -> (e.getName() != null && e.getName().toLowerCase().contains(lowerKeyword)) ||
                            (e.getDescription() != null && e.getDescription().toLowerCase().contains(lowerKeyword)))
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByName(String name) {
        return findByName(name).isPresent();
    }

    @Override
    public long countByStatus(String status) {
        return findByStatus(status).size();
    }

    @Override
    public Iterable<ExampleEntity> findAll() {
        return storageService.loadAll(FILE_NAME, ExampleEntity.class);
    }
    
    private List<ExampleEntity> findAllAsList() {
        return storageService.loadAll(FILE_NAME, ExampleEntity.class);
    }

    @Override
    public Optional<ExampleEntity> findById(Long id) {
        return findAllAsList().stream()
                .filter(e -> id.equals(e.getId()))
                .findFirst();
    }

    @Override
    public ExampleEntity save(ExampleEntity entity) {
        List<ExampleEntity> entities = findAllAsList();
        
        if (entity.getId() == null) {
            entity.setId(idGenerator.getAndIncrement());
            entity.setCreatedAtIfNull();
        } else {
            entities.removeIf(e -> entity.getId().equals(e.getId()));
        }
        entity.touch();
        
        entities.add(entity);
        storageService.saveAll(FILE_NAME, entities);
        return entity;
    }

    @Override
    public void deleteById(Long id) {
        List<ExampleEntity> entities = findAllAsList();
        entities.removeIf(e -> id.equals(e.getId()));
        storageService.saveAll(FILE_NAME, entities);
    }

    @Override
    public void delete(ExampleEntity entity) {
        deleteById(entity.getId());
    }

    @Override
    public long count() {
        return findAllAsList().size();
    }

    @Override
    public boolean existsById(Long id) {
        return findById(id).isPresent();
    }

    @Override
    public <S extends ExampleEntity> List<S> saveAll(Iterable<S> entities) {
        List<ExampleEntity> allEntities = findAllAsList();
        List<S> saved = new java.util.ArrayList<>();
        
        for (S entity : entities) {
            if (entity.getId() == null) {
                entity.setId(idGenerator.getAndIncrement());
                entity.setCreatedAtIfNull();
            } else {
                allEntities.removeIf(e -> entity.getId().equals(e.getId()));
            }
            entity.touch();
            allEntities.add(entity);
            saved.add(entity);
        }
        
        storageService.saveAll(FILE_NAME, allEntities);
        return saved;
    }

    @Override
    public void deleteAll() {
        storageService.saveAll(FILE_NAME, new java.util.ArrayList<>());
    }

    @Override
    public void deleteAll(Iterable<? extends ExampleEntity> entities) {
        List<ExampleEntity> allEntities = findAllAsList();
        List<Long> idsToDelete = new java.util.ArrayList<>();
        entities.forEach(e -> idsToDelete.add(e.getId()));
        allEntities.removeIf(e -> idsToDelete.contains(e.getId()));
        storageService.saveAll(FILE_NAME, allEntities);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> ids) {
        List<ExampleEntity> entities = findAllAsList();
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        entities.removeIf(e -> idsList.contains(e.getId()));
        storageService.saveAll(FILE_NAME, entities);
    }

    @Override
    public List<ExampleEntity> findAllById(Iterable<Long> ids) {
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        return findAllAsList().stream()
                .filter(e -> idsList.contains(e.getId()))
                .collect(Collectors.toList());
    }
}

