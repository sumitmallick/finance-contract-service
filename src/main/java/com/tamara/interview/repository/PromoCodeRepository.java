package com.tamara.interview.repository;

import com.tamara.interview.model.PromoCode;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface PromoCodeRepository extends CrudRepository<PromoCode, Long> {
    
    Optional<PromoCode> findByCode(String code);
    
    Optional<PromoCode> findByCodeAndIsActiveTrue(String code);
    
    Optional<PromoCode> findValidPromoCode(String code, LocalDate currentDate);
    
    boolean existsByCode(String code);
}

