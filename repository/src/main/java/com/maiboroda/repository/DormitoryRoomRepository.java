package com.maiboroda.repository;

import com.google.gson.reflect.TypeToken;
import com.maiboroda.entity.DormitoryRoom;

import java.lang.reflect.Type;
import java.util.List;
import java.util.stream.Collectors;

public class DormitoryRoomRepository extends JsonRepository<DormitoryRoom> {
    private static final String FILE_PATH = "data/dormitory_rooms.json";
    private static final Type LIST_TYPE = new TypeToken<List<DormitoryRoom>>() {
    }.getType();

    public DormitoryRoomRepository() {
        super(FILE_PATH, LIST_TYPE);
    }

    @Override
    protected Long getId(DormitoryRoom entity) {
        return entity.getId();
    }

    @Override
    protected void setId(DormitoryRoom entity, Long id) {
        entity.setId(id);
    }

    public List<DormitoryRoom> findByDormitoryId(Long dormitoryId) {
        return storage.values().stream()
                .filter(r -> dormitoryId.equals(r.getDormitoryId()))
                .collect(Collectors.toList());
    }

    public List<DormitoryRoom> findAvailableRooms() {
        return storage.values().stream()
                .filter(DormitoryRoom::hasAvailableSpace)
                .collect(Collectors.toList());
    }
}