package com.maiboroda.repository;

import com.google.gson.reflect.TypeToken;
import com.maiboroda.entity.Group;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class GroupRepository extends JsonRepository<Group> {
    private static final String FILE_PATH = "data/groups.json";
    private static final Type LIST_TYPE = new TypeToken<List<Group>>(){}.getType();

    public GroupRepository() {
        super(FILE_PATH, LIST_TYPE);
    }

    @Override
    protected Long getId(Group entity) {
        return entity.getId();
    }

    @Override
    protected void setId(Group entity, Long id) {
        entity.setId(id);
    }

    public Optional<Group> findByName(String name) {
        return storage.values().stream()
                .filter(g -> name.equals(g.getName()))
                .findFirst();
    }

    public List<Group> findByCourse(int course) {
        return storage.values().stream()
                .filter(g -> g.getCourse() == course)
                .collect(Collectors.toList());
    }

    public List<Group> findByFaculty(String faculty) {
        return storage.values().stream()
                .filter(g -> faculty.equals(g.getFaculty()))
                .collect(Collectors.toList());
    }
}