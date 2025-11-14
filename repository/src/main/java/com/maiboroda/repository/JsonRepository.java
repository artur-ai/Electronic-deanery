package com.maiboroda.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public abstract class JsonRepository<T> implements Repository<T> {
    protected final String filePath;
    protected final Gson gson;
    protected final Type listType;
    protected final AtomicLong idGenerator;
    protected Map<Long, T> storage;

    public JsonRepository(String filePath, Type listType) {
        this.filePath = filePath;
        this.listType = listType;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
        this.storage = new HashMap<>();
        this.idGenerator = new AtomicLong(0);
        loadFromFile();
    }

    protected abstract Long getId(T entity);
    protected abstract void setId(T entity, Long id);

    @Override
    public T save(T entity) {
        Long id = getId(entity);
        if (id == null) {
            id = idGenerator.incrementAndGet();
            setId(entity, id);
        } else {
            if (id > idGenerator.get()) {
                idGenerator.set(id);
            }
        }
        storage.put(id, entity);
        saveToFile();
        return entity;
    }

    @Override
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void delete(Long id) {
        storage.remove(id);
        saveToFile();
    }

    @Override
    public void deleteAll() {
        storage.clear();
        saveToFile();
    }

    @Override
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    protected void saveToFile() {
        try {
            Files.createDirectories(Paths.get(filePath).getParent());
            try (Writer writer = new FileWriter(filePath)) {
                gson.toJson(new ArrayList<>(storage.values()), writer);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save data to file: " + filePath, e);
        }
    }

    protected void loadFromFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }

        try (Reader reader = new FileReader(file)) {
            List<T> entities = gson.fromJson(reader, listType);
            if (entities != null) {
                storage.clear();
                for (T entity : entities) {
                    Long id = getId(entity);
                    storage.put(id, entity);
                    if (id > idGenerator.get()) {
                        idGenerator.set(id);
                    }
                }
            }
        } catch (com.google.gson.JsonSyntaxException | com.google.gson.JsonIOException e) {
            System.err.println("Warning: Failed to parse JSON file: " + filePath + ". Starting with empty storage.");
            storage.clear();
            idGenerator.set(0);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load data from file: " + filePath, e);
        }
    }
}