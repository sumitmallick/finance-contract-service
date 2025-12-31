package com.tamara.interview.repository.impl;

import com.tamara.interview.model.MurabahaContract;
import com.tamara.interview.repository.MurabahaContractRepository;
import com.tamara.interview.storage.JsonStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class JsonMurabahaContractRepository implements MurabahaContractRepository {

    private static final String FILE_NAME = "murabaha_contracts.json";
    private final JsonStorageService storageService;
    private final AtomicLong idGenerator = new AtomicLong(1);

    public JsonMurabahaContractRepository(JsonStorageService storageService) {
        this.storageService = storageService;
        initializeIdGenerator();
    }

    private void initializeIdGenerator() {
        List<MurabahaContract> all = findAllAsList();
        if (!all.isEmpty()) {
            long maxId = all.stream()
                    .mapToLong(c -> c.getId() != null ? c.getId() : 0)
                    .max()
                    .orElse(0);
            idGenerator.set(maxId + 1);
        }
    }

    @Override
    public Optional<MurabahaContract> findByContractId(String contractId) {
        return findAllAsList().stream()
                .filter(c -> contractId.equals(c.getContractId()))
                .findFirst();
    }

    @Override
    public List<MurabahaContract> findByCustomerId(String customerId) {
        return findAllAsList().stream()
                .filter(c -> customerId.equals(c.getCustomerId()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByContractId(String contractId) {
        return findByContractId(contractId).isPresent();
    }

    @Override
    public Iterable<MurabahaContract> findAll() {
        return storageService.loadAll(FILE_NAME, MurabahaContract.class);
    }
    
    private List<MurabahaContract> findAllAsList() {
        return storageService.loadAll(FILE_NAME, MurabahaContract.class);
    }

    @Override
    public Optional<MurabahaContract> findById(Long id) {
        return findAllAsList().stream()
                .filter(c -> id.equals(c.getId()))
                .findFirst();
    }

    @Override
    public MurabahaContract save(MurabahaContract contract) {
        List<MurabahaContract> contracts = findAllAsList();
        
        if (contract.getId() == null) {
            contract.setId(idGenerator.getAndIncrement());
            contract.setCreatedAtIfNull();
        } else {
            contracts.removeIf(c -> contract.getId().equals(c.getId()));
        }
        contract.touch();
        
        contracts.add(contract);
        storageService.saveAll(FILE_NAME, contracts);
        return contract;
    }

    @Override
    public void deleteById(Long id) {
        List<MurabahaContract> contracts = findAllAsList();
        contracts.removeIf(c -> id.equals(c.getId()));
        storageService.saveAll(FILE_NAME, contracts);
    }

    @Override
    public void delete(MurabahaContract contract) {
        deleteById(contract.getId());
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
    public <S extends MurabahaContract> List<S> saveAll(Iterable<S> entities) {
        List<MurabahaContract> contracts = findAllAsList();
        List<S> saved = new java.util.ArrayList<>();
        
        for (S entity : entities) {
            if (entity.getId() == null) {
                entity.setId(idGenerator.getAndIncrement());
            } else {
                contracts.removeIf(c -> entity.getId().equals(c.getId()));
            }
            contracts.add(entity);
            saved.add(entity);
        }
        
        storageService.saveAll(FILE_NAME, contracts);
        return saved;
    }

    @Override
    public void deleteAll() {
        storageService.saveAll(FILE_NAME, new java.util.ArrayList<>());
    }

    @Override
    public void deleteAll(Iterable<? extends MurabahaContract> entities) {
        List<MurabahaContract> contracts = findAllAsList();
        List<Long> idsToDelete = new java.util.ArrayList<>();
        entities.forEach(e -> idsToDelete.add(e.getId()));
        contracts.removeIf(c -> idsToDelete.contains(c.getId()));
        storageService.saveAll(FILE_NAME, contracts);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> ids) {
        List<MurabahaContract> contracts = findAllAsList();
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        contracts.removeIf(c -> idsList.contains(c.getId()));
        storageService.saveAll(FILE_NAME, contracts);
    }

    @Override
    public List<MurabahaContract> findAllById(Iterable<Long> ids) {
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        return findAllAsList().stream()
                .filter(c -> idsList.contains(c.getId()))
                .collect(Collectors.toList());
    }
}

