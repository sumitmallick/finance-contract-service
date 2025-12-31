package com.tamara.interview.repository;

import com.tamara.interview.model.Customer;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends CrudRepository<Customer, Long> {
    
    Optional<Customer> findByCustomerId(String customerId);
    
    Optional<Customer> findByEmail(String email);
    
    boolean existsByCustomerId(String customerId);
    
    boolean existsByEmail(String email);
}

