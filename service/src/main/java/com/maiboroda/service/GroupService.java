package com.maiboroda.service;

import com.maiboroda.entity.Group;
import com.maiboroda.entity.Student;
import com.maiboroda.repository.GroupRepository;
import com.maiboroda.repository.StudentRepository;
import com.maiboroda.service.exception.EntityNotFoundException;
import com.maiboroda.service.exception.StudentAlreadyInGroupException;
import com.maiboroda.service.exception.ValidationException;

import java.util.List;

public class GroupService {
    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;

    public GroupService(GroupRepository groupRepository, StudentRepository studentRepository) {
        this.groupRepository = groupRepository;
        this.studentRepository = studentRepository;
    }

    public Group createGroup(String name, int course, String specialty, String faculty) {
        validateGroupData(name, course, specialty, faculty);

        Group group = new Group(null, name, course, specialty, faculty);
        return groupRepository.save(group);
    }

    public Group updateGroup(Long id, String name, int course, String specialty, String faculty) {
        Group group = getGroupById(id);

        if (name != null && !name.isEmpty()) {
            group.setName(name);
        }
        if (course > 0 && course <= 6) {
            group.setCourse(course);
        }
        if (specialty != null && !specialty.isEmpty()) {
            group.setSpecialty(specialty);
        }
        if (faculty != null && !faculty.isEmpty()) {
            group.setFaculty(faculty);
        }

        return groupRepository.save(group);
    }

    public void deleteGroup(Long id) {
        if (!groupRepository.existsById(id)) {
            throw new EntityNotFoundException("Group", id);
        }

        List<Student> students = studentRepository.findByGroupId(id);
        for (Student student : students) {
            student.setGroupId(null);
            studentRepository.save(student);
        }

        groupRepository.delete(id);
    }

    public Group getGroupById(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group", id));
    }

    public List<Group> getAllGroups() {
        return groupRepository.findAll();
    }

    public List<Group> getGroupsByCourse(int course) {
        return groupRepository.findByCourse(course);
    }

    public void addStudentToGroup(Long studentId, Long groupId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student", studentId));
        Group group = getGroupById(groupId);

        if (student.getGroupId() != null) {
            if (student.getGroupId().equals(groupId)) {
                throw new StudentAlreadyInGroupException(studentId, group.getName());
            }
        }

        student.setGroupId(groupId);
        studentRepository.save(student);
    }

    public void removeStudentFromGroup(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student", studentId));

        if (student.getGroupId() == null) {
            throw new ValidationException("Student is not in any group");
        }

        student.setGroupId(null);
        studentRepository.save(student);
    }

    private void validateGroupData(String name, int course, String specialty, String faculty) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Group name cannot be empty");
        }
        if (course < 1 || course > 6) {
            throw new ValidationException("Course must be between 1 and 6");
        }
        if (specialty == null || specialty.trim().isEmpty()) {
            throw new ValidationException("Specialty cannot be empty");
        }
        if (faculty == null || faculty.trim().isEmpty()) {
            throw new ValidationException("Faculty cannot be empty");
        }
    }
}