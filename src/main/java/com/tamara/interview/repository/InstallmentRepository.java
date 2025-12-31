package com.tamara.interview.repository;

import com.tamara.interview.model.Installment;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstallmentRepository extends CrudRepository<Installment, Long> {
    
    List<Installment> findByContractId(String contractId);
    
    List<Installment> findByContractIdOrderByInstallmentNumberAsc(String contractId);
}

