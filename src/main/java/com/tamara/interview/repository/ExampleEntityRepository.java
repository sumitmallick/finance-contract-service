package com.tamara.interview.repository;

import com.tamara.interview.model.ExampleEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExampleEntityRepository extends CrudRepository<ExampleEntity, Long> {
    
    Optional<ExampleEntity> findByName(String name);
    
    List<ExampleEntity> findByStatus(String status);
    
    List<ExampleEntity> findByIsActiveTrue();
    
    List<ExampleEntity> searchByKeyword(String keyword);
    
    boolean existsByName(String name);
    
    long countByStatus(String status);
}

