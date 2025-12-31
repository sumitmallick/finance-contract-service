package com.tamara.interview.service;

import com.tamara.interview.exception.BusinessException;
import com.tamara.interview.exception.ResourceNotFoundException;
import com.tamara.interview.model.ExampleEntity;
import com.tamara.interview.repository.ExampleEntityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExampleEntityService {

    private final ExampleEntityRepository repository;

    public ExampleEntity create(ExampleEntity entity) {
        log.info("Creating new entity with name: {}", entity.getName());
        
        if (entity.getName() == null || entity.getName().trim().isEmpty()) {
            throw new BusinessException("Entity name cannot be null or empty", "INVALID_NAME");
        }
        
        if (repository.existsByName(entity.getName())) {
            throw new BusinessException(
                String.format("Entity with name '%s' already exists", entity.getName()),
                "DUPLICATE_NAME"
            );
        }
        
        if (entity.getStatus() == null) {
            entity.setStatus("ACTIVE");
        }
        
        if (entity.getIsActive() == null) {
            entity.setIsActive(true);
        }
        
        return repository.save(entity);
    }

    public ExampleEntity findById(Long id) {
        log.debug("Finding entity by id: {}", id);
        
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID must be a positive number");
        }
        
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExampleEntity", id));
    }

    public List<ExampleEntity> findAll() {
        log.debug("Finding all entities");
        List<ExampleEntity> all = new java.util.ArrayList<>();
        repository.findAll().forEach(all::add);
        return all;
    }

    public List<ExampleEntity> findByStatus(String status) {
        log.debug("Finding entities by status: {}", status);
        
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        
        return repository.findByStatus(status);
    }

    public List<ExampleEntity> searchByKeyword(String keyword) {
        log.debug("Searching entities by keyword: {}", keyword);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        
        return repository.searchByKeyword(keyword.trim());
    }

    public ExampleEntity update(Long id, ExampleEntity updatedEntity) {
        log.info("Updating entity with id: {}", id);
        
        ExampleEntity existingEntity = findById(id);
        
        if (updatedEntity.getName() != null && !updatedEntity.getName().equals(existingEntity.getName())) {
            if (repository.existsByName(updatedEntity.getName())) {
                throw new BusinessException(
                    String.format("Entity with name '%s' already exists", updatedEntity.getName()),
                    "DUPLICATE_NAME"
                );
            }
            existingEntity.setName(updatedEntity.getName());
        }
        
        if (updatedEntity.getDescription() != null) {
            existingEntity.setDescription(updatedEntity.getDescription());
        }
        
        if (updatedEntity.getStatus() != null) {
            existingEntity.setStatus(updatedEntity.getStatus());
        }
        
        if (updatedEntity.getIsActive() != null) {
            existingEntity.setIsActive(updatedEntity.getIsActive());
        }
        
        return repository.save(existingEntity);
    }

    public void delete(Long id) {
        log.info("Deleting entity with id: {}", id);
        
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("ExampleEntity", id);
        }
        
        repository.deleteById(id);
    }

    public void deactivate(Long id) {
        log.info("Deactivating entity with id: {}", id);
        
        ExampleEntity entity = findById(id);
        entity.setIsActive(false);
        entity.setStatus("INACTIVE");
        repository.save(entity);
    }
}

