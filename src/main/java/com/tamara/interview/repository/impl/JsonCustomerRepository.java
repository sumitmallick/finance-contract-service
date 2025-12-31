package com.tamara.interview.repository.impl;

import com.tamara.interview.model.Customer;
import com.tamara.interview.repository.CustomerRepository;
import com.tamara.interview.storage.JsonStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class JsonCustomerRepository implements CustomerRepository {

    private static final String FILE_NAME = "customers.json";
    private final JsonStorageService storageService;
    private final AtomicLong idGenerator = new AtomicLong(1);

    public JsonCustomerRepository(JsonStorageService storageService) {
        this.storageService = storageService;
        initializeIdGenerator();
    }

    private void initializeIdGenerator() {
        List<Customer> all = findAllAsList();
        if (!all.isEmpty()) {
            long maxId = all.stream()
                    .mapToLong(c -> c.getId() != null ? c.getId() : 0)
                    .max()
                    .orElse(0);
            idGenerator.set(maxId + 1);
        }
    }

    @Override
    public Optional<Customer> findByCustomerId(String customerId) {
        return findAllAsList().stream()
                .filter(c -> customerId.equals(c.getCustomerId()))
                .findFirst();
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        return findAllAsList().stream()
                .filter(c -> email.equals(c.getEmail()))
                .findFirst();
    }

    @Override
    public boolean existsByCustomerId(String customerId) {
        return findByCustomerId(customerId).isPresent();
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public Iterable<Customer> findAll() {
        return storageService.loadAll(FILE_NAME, Customer.class);
    }
    
    private List<Customer> findAllAsList() {
        return storageService.loadAll(FILE_NAME, Customer.class);
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return findAllAsList().stream()
                .filter(c -> id.equals(c.getId()))
                .findFirst();
    }

    @Override
    public Customer save(Customer customer) {
        List<Customer> customers = findAllAsList();
        
        if (customer.getId() == null) {
            customer.setId(idGenerator.getAndIncrement());
            customer.setCreatedAtIfNull();
        } else {
            customers.removeIf(c -> customer.getId().equals(c.getId()));
        }
        customer.touch();
        
        customers.add(customer);
        storageService.saveAll(FILE_NAME, customers);
        return customer;
    }

    @Override
    public void deleteById(Long id) {
        List<Customer> customers = findAllAsList();
        customers.removeIf(c -> id.equals(c.getId()));
        storageService.saveAll(FILE_NAME, customers);
    }

    @Override
    public void delete(Customer customer) {
        deleteById(customer.getId());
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
    public <S extends Customer> List<S> saveAll(Iterable<S> entities) {
        List<Customer> customers = findAllAsList();
        List<S> saved = new java.util.ArrayList<>();
        
        for (S entity : entities) {
            if (entity.getId() == null) {
                entity.setId(idGenerator.getAndIncrement());
            } else {
                customers.removeIf(c -> entity.getId().equals(c.getId()));
            }
            customers.add(entity);
            saved.add(entity);
        }
        
        storageService.saveAll(FILE_NAME, customers);
        return saved;
    }

    @Override
    public void deleteAll() {
        storageService.saveAll(FILE_NAME, new java.util.ArrayList<>());
    }

    @Override
    public void deleteAll(Iterable<? extends Customer> entities) {
        List<Customer> customers = findAllAsList();
        List<Long> idsToDelete = new java.util.ArrayList<>();
        entities.forEach(e -> idsToDelete.add(e.getId()));
        customers.removeIf(c -> idsToDelete.contains(c.getId()));
        storageService.saveAll(FILE_NAME, customers);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> ids) {
        List<Customer> customers = findAllAsList();
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        customers.removeIf(c -> idsList.contains(c.getId()));
        storageService.saveAll(FILE_NAME, customers);
    }

    @Override
    public List<Customer> findAllById(Iterable<Long> ids) {
        List<Long> idsList = new java.util.ArrayList<>();
        ids.forEach(idsList::add);
        return findAllAsList().stream()
                .filter(c -> idsList.contains(c.getId()))
                .collect(Collectors.toList());
    }
}

