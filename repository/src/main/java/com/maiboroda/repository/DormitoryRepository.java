package com.maiboroda.repository;

import com.google.gson.reflect.TypeToken;
import com.maiboroda.entity.Dormitory;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;

public class DormitoryRepository extends JsonRepository<Dormitory> {
    private static final String FILE_PATH = "data/dormitories.json";
    private static final Type LIST_TYPE = new TypeToken<List<Dormitory>>() {
    }.getType();

    public DormitoryRepository() {
        super(FILE_PATH, LIST_TYPE);
    }

    @Override
    protected Long getId(Dormitory entity) {
        return entity.getId();
    }

    @Override
    protected void setId(Dormitory entity, Long id) {
        entity.setId(id);
    }

    public Optional<Dormitory> findByNumber(String number) {
        return storage.values().stream()
                .filter(d -> number.equals(d.getNumber()))
                .findFirst();
    }
}