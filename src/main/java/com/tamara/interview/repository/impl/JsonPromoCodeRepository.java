package com.tamara.interview.repository.impl;

import com.tamara.interview.model.PromoCode;
import com.tamara.interview.repository.PromoCodeRepository;
import com.tamara.interview.storage.JsonStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class JsonPromoCodeRepository implements PromoCodeRepository {

    private static final String FILE_NAME = "promo_codes.json";
    private final JsonStorageService storageService;
    private final AtomicLong idGenerator = new AtomicLong(1);

    public JsonPromoCodeRepository(JsonStorageService storageService) {
        this.storageService = storageService;
        initializeIdGenerator();
    }

    private void initializeIdGenerator() {
        List<PromoCode> all = findAllAsList();
        if (!all.isEmpty()) {
            long maxId = all.stream()
                    .mapToLong(p -> p.getId() != null ? p.getId() : 0)
                    .max()
                    .orElse(0);
            idGenerator.set(maxId + 1);
        }
    }

    @Override
    public Optional<PromoCode> findByCode(String code) {
        return findAllAsList().stream()
                .filter(p -> code.equals(p.getCode()))
                .findFirst();
    }

    @Override
    public Optional<PromoCode> findByCodeAndIsActiveTrue(String code) {
        return findAllAsList().stream()
                .filter(p -> code.equals(p.getCode()) && Boolean.TRUE.equals(p.getIsActive()))
                .findFirst();
    }

    @Override
    public Optional<PromoCode> findValidPromoCode(String code, LocalDate currentDate) {
        return findAllAsList().stream()
                .filter(p -> code.equals(p.getCode()))
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .filter(p -> p.getValidUntil() == null || !p.getValidUntil().isBefore(currentDate))
                .filter(p -> p.getUsageLimit() == null || p.getUsageCount() < p.getUsageLimit())
                .findFirst();
    }

    @Override
    public boolean existsByCode(String code) {
        return findByCode(code).isPresent();
    }

    @Override
    public Iterable<PromoCode> findAll() {
        return storageService.loadAll(FILE_NAME, PromoCode.class);
    }
    
    private List<PromoCode> findAllAsList() {
        return storageService.loadAll(FILE_NAME, PromoCode.class);
    }

    @Override
    public Optional<PromoCode> findById(Long id) {
        return findAllAsList().stream()
                .filter(p -> id.equals(p.getId()))
                .findFirst();
    }

    @Override
    public PromoCode save(PromoCode promoCode) {
        List<PromoCode> codes = findAllAsList();
        
        if (promoCode.getId() == null) {
            promoCode.setId(idGenerator.getAndIncrement());
            promoCode.setCreatedAtIfNull();
        } else {
            codes.removeIf(p -> promoCode.getId().equals(p.getId()));
        }
        promoCode.touch();
        
        codes.add(promoCode);
        storageService.saveAll(FILE_NAME, codes);
        return promoCode;
    }

    @Override
    public void deleteById(Long id) {
        List<PromoCode> codes = findAllAsList();
        codes.removeIf(p -> id.equals(p.getId()));
        storageService.saveAll(FILE_NAME, codes);
    }

    @Override
    public void delete(PromoCode promoCode) {
        deleteById(promoCode.getId());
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
    public <S extends PromoCode> List<S> saveAll(Iterable<S> entities) {
        List<PromoCode> codes = findAllAsList();
        List<S> saved = new java.util.ArrayList<>();
        
        for (S entity : entities) {
            if (entity.getId() == null) {
                entity.setId(idGenerator.getAndIncrement());
            } else {
                codes.removeIf(p -> entity.getId().equals(p.getId()));
            }
            codes.add(entity);
            saved.add(entity);
        }
        
        storageService.saveAll(FILE_NAME, codes);
        return saved;
    }

    @Override
    public void deleteAll() {
        storageService.saveAll(FILE_NAME, new java.util.ArrayList<>());
    }

    @Override
    public void deleteAll(Iterable<? extends PromoCode> entities) {
        List<PromoCode> codes = findAllAsList();
        List<Long> idsToDelete = new java.util.ArrayList<>();
        entities.forEach(e -> idsToDelete.add(e.getId()));
        codes.removeIf(p -> idsToDelete.contains(p.getId()));
        storageService.saveAll(FILE_NAME, codes);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> ids) {
        List<PromoCode> codes = findAllAsList();
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        codes.removeIf(p -> idsList.contains(p.getId()));
        storageService.saveAll(FILE_NAME, codes);
    }

    @Override
    public List<PromoCode> findAllById(Iterable<Long> ids) {
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        return findAllAsList().stream()
                .filter(p -> idsList.contains(p.getId()))
                .collect(Collectors.toList());
    }
}

