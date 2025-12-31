package com.tamara.interview.repository.impl;

import com.tamara.interview.model.Installment;
import com.tamara.interview.repository.InstallmentRepository;
import com.tamara.interview.storage.JsonStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class JsonInstallmentRepository implements InstallmentRepository {

    private static final String FILE_NAME = "installments.json";
    private final JsonStorageService storageService;
    private final AtomicLong idGenerator = new AtomicLong(1);

    public JsonInstallmentRepository(JsonStorageService storageService) {
        this.storageService = storageService;
        initializeIdGenerator();
    }

    private void initializeIdGenerator() {
        List<Installment> all = findAllAsList();
        if (!all.isEmpty()) {
            long maxId = all.stream()
                    .mapToLong(i -> i.getId() != null ? i.getId() : 0)
                    .max()
                    .orElse(0);
            idGenerator.set(maxId + 1);
        }
    }

    @Override
    public List<Installment> findByContractId(String contractId) {
        return findAllAsList().stream()
                .filter(i -> contractId.equals(i.getContractId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Installment> findByContractIdOrderByInstallmentNumberAsc(String contractId) {
        return findByContractId(contractId).stream()
                .sorted(Comparator.comparing(Installment::getInstallmentNumber))
                .collect(Collectors.toList());
    }

    @Override
    public Iterable<Installment> findAll() {
        return storageService.loadAll(FILE_NAME, Installment.class);
    }
    
    private List<Installment> findAllAsList() {
        return storageService.loadAll(FILE_NAME, Installment.class);
    }

    @Override
    public java.util.Optional<Installment> findById(Long id) {
        return findAllAsList().stream()
                .filter(i -> id.equals(i.getId()))
                .findFirst();
    }

    @Override
    public Installment save(Installment installment) {
        List<Installment> installments = findAllAsList();
        
        if (installment.getId() == null) {
            installment.setId(idGenerator.getAndIncrement());
            installment.setCreatedAtIfNull();
        } else {
            installments.removeIf(i -> installment.getId().equals(i.getId()));
        }
        installment.touch();
        
        installments.add(installment);
        storageService.saveAll(FILE_NAME, installments);
        return installment;
    }

    @Override
    public void deleteById(Long id) {
        List<Installment> installments = findAllAsList();
        installments.removeIf(i -> id.equals(i.getId()));
        storageService.saveAll(FILE_NAME, installments);
    }

    @Override
    public void delete(Installment installment) {
        deleteById(installment.getId());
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
    public <S extends Installment> List<S> saveAll(Iterable<S> entities) {
        List<Installment> installments = findAllAsList();
        List<S> saved = new java.util.ArrayList<>();
        
        for (S entity : entities) {
            if (entity.getId() == null) {
                entity.setId(idGenerator.getAndIncrement());
            } else {
                installments.removeIf(i -> entity.getId().equals(i.getId()));
            }
            installments.add(entity);
            saved.add(entity);
        }
        
        storageService.saveAll(FILE_NAME, installments);
        return saved;
    }

    @Override
    public void deleteAll() {
        storageService.saveAll(FILE_NAME, new java.util.ArrayList<>());
    }

    @Override
    public void deleteAll(Iterable<? extends Installment> entities) {
        List<Installment> installments = findAllAsList();
        List<Long> idsToDelete = new java.util.ArrayList<>();
        entities.forEach(e -> idsToDelete.add(e.getId()));
        installments.removeIf(i -> idsToDelete.contains(i.getId()));
        storageService.saveAll(FILE_NAME, installments);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> ids) {
        List<Installment> installments = findAllAsList();
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        installments.removeIf(i -> idsList.contains(i.getId()));
        storageService.saveAll(FILE_NAME, installments);
    }

    @Override
    public List<Installment> findAllById(Iterable<Long> ids) {
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        return findAllAsList().stream()
                .filter(i -> idsList.contains(i.getId()))
                .collect(Collectors.toList());
    }
}

