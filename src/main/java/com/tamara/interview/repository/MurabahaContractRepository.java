package com.tamara.interview.repository;

import com.tamara.interview.model.MurabahaContract;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MurabahaContractRepository extends CrudRepository<MurabahaContract, Long> {
    
    Optional<MurabahaContract> findByContractId(String contractId);
    
    List<MurabahaContract> findByCustomerId(String customerId);
    
    boolean existsByContractId(String contractId);
}

