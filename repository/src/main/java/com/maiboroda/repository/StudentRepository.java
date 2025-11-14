package com.maiboroda.repository;

import com.google.gson.reflect.TypeToken;
import com.maiboroda.entity.Student;

import java.lang.reflect.Type;
import java.util.List;
import java.util.stream.Collectors;

public class StudentRepository extends JsonRepository<Student> {
    private static final String FILE_PATH = "data/students.json";
    private static final Type LIST_TYPE = new TypeToken<List<Student>>(){}.getType();

    public StudentRepository() {
        super(FILE_PATH, LIST_TYPE);
    }

    @Override
    protected Long getId(Student entity) {
        return entity.getId();
    }

    @Override
    protected void setId(Student entity, Long id) {
        entity.setId(id);
    }

    public List<Student> findByGroupId(Long groupId) {
        return storage.values().stream()
                .filter(s -> groupId.equals(s.getGroupId()))
                .collect(Collectors.toList());
    }

    public List<Student> findStudentsWithoutDormitory() {
        return storage.values().stream()
                .filter(s -> s.getDormitoryRoomId() == null)
                .collect(Collectors.toList());
    }
}