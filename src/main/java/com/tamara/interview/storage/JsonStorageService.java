package com.tamara.interview.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Slf4j
@Service
public class JsonStorageService {

    private final ObjectMapper objectMapper;
    private final String storageDirectory;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public JsonStorageService(
            ObjectMapper objectMapper,
            @Value("${app.storage.directory:./data}") String storageDirectory) {
        this.objectMapper = objectMapper.copy();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.storageDirectory = storageDirectory;
        initializeStorageDirectory();
    }

    private void initializeStorageDirectory() {
        try {
            Path path = Paths.get(storageDirectory);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("Created storage directory: {}", storageDirectory);
            }
        } catch (IOException e) {
            log.error("Failed to create storage directory: {}", storageDirectory, e);
            throw new RuntimeException("Failed to initialize storage directory", e);
        }
    }

    public <T> List<T> loadAll(String fileName, Class<T> clazz) {
        lock.readLock().lock();
        try {
            File file = getFile(fileName);
            if (!file.exists()) {
                return new ArrayList<>();
            }

            CollectionType collectionType = TypeFactory.defaultInstance()
                    .constructCollectionType(List.class, clazz);
            return objectMapper.readValue(file, collectionType);
        } catch (IOException e) {
            log.error("Failed to load data from file: {}", fileName, e);
            return new ArrayList<>();
        } finally {
            lock.readLock().unlock();
        }
    }

    public <T> void saveAll(String fileName, List<T> data) {
        lock.writeLock().lock();
        try {
            File file = getFile(fileName);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, data);
            log.debug("Saved {} items to file: {}", data.size(), fileName);
        } catch (IOException e) {
            log.error("Failed to save data to file: {}", fileName, e);
            throw new RuntimeException("Failed to save data", e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private File getFile(String fileName) {
        return Paths.get(storageDirectory, fileName).toFile();
    }
}

