package com.maiboroda.service;

import com.maiboroda.entity.Student;
import com.maiboroda.repository.StudentRepository;
import com.maiboroda.service.exception.EntityNotFoundException;
import com.maiboroda.service.exception.ValidationException;

import java.time.LocalDate;
import java.util.List;

public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(String firstName, String lastName, String middleName,
                                 String studentId, LocalDate birthDate,
                                 String phoneNumber, String email) {
        validateStudentData(firstName, lastName, studentId, birthDate);

        Student student = new Student(null, firstName, lastName, middleName,
                studentId, birthDate, phoneNumber, email);
        return studentRepository.save(student);
    }

    public Student updateStudent(Long id, String firstName, String lastName,
                                 String middleName, String phoneNumber, String email) {
        Student student = getStudentById(id);

        if (firstName != null && !firstName.isEmpty()) {
            student.setFirstName(firstName);
        }
        if (lastName != null && !lastName.isEmpty()) {
            student.setLastName(lastName);
        }
        if (middleName != null) {
            student.setMiddleName(middleName);
        }
        if (phoneNumber != null) {
            student.setPhoneNumber(phoneNumber);
        }
        if (email != null) {
            student.setEmail(email);
        }

        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new EntityNotFoundException("Student", id);
        }
        studentRepository.delete(id);
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student", id));
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Student> getStudentsByGroup(Long groupId) {
        return studentRepository.findByGroupId(groupId);
    }

    public List<Student> getStudentsWithoutDormitory() {
        return studentRepository.findStudentsWithoutDormitory();
    }

    private void validateStudentData(String firstName, String lastName,
                                     String studentId, LocalDate birthDate) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new ValidationException("First name cannot be empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new ValidationException("Last name cannot be empty");
        }
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new ValidationException("Student ID cannot be empty");
        }
        if (birthDate == null) {
            throw new ValidationException("Birth date cannot be null");
        }
        if (birthDate.isAfter(LocalDate.now().minusYears(16))) {
            throw new ValidationException("Student must be at least 16 years old");
        }
    }
}