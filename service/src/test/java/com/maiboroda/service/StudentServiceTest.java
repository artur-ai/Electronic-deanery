package com.maiboroda.service;

import com.maiboroda.entity.Student;
import com.maiboroda.repository.StudentRepository;
import com.maiboroda.service.exception.EntityNotFoundException;
import com.maiboroda.service.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentService Tests (100% coverage)")
public class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student validStudent;
    private final Long TEST_ID = 1L;

    @BeforeEach
    void setUp() {
        validStudent = new Student(TEST_ID, "Іван", "Петров", "Сергійович",
                "ST12345", LocalDate.now().minusYears(20), "123456789", "i.petrov@mail.com");
    }


    @Test
    void createStudent_ValidData_ReturnsSavedStudent() {
        when(studentRepository.save(any(Student.class))).thenReturn(validStudent);

        Student result = studentService.createStudent(
                "Іван", "Петров", "Сергійович", "ST12345",
                LocalDate.now().minusYears(20), "123456789", "i.petrov@mail.com");

        assertNotNull(result);
        assertEquals(TEST_ID, result.getId());
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    void createStudent_InvalidName_ThrowsValidationException() {
        assertThrows(ValidationException.class, () ->
                studentService.createStudent("", "Петров", "С.", "ST12345",
                        LocalDate.now().minusYears(20), "123", "a@b.com"));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void createStudent_TooYoung_ThrowsValidationException() {
        assertThrows(ValidationException.class, () ->
                studentService.createStudent("Іван", "Петров", "С.", "ST12345",
                        LocalDate.now().minusYears(15), "123", "a@b.com"));
    }

    @Test
    void getStudentById_StudentExists_ReturnsStudent() {
        when(studentRepository.findById(TEST_ID)).thenReturn(Optional.of(validStudent));

        Student found = studentService.getStudentById(TEST_ID);

        assertEquals(validStudent, found);
    }

    @Test
    void getStudentById_StudentNotFound_ThrowsEntityNotFoundException() {
        when(studentRepository.findById(TEST_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> studentService.getStudentById(TEST_ID));
    }


    @Test
    void updateStudent_ValidData_UpdatesAndSavesStudent() {
        String newFirstName = "Олексій";
        String newEmail = "o.petrov@mail.com";
        when(studentRepository.findById(TEST_ID)).thenReturn(Optional.of(validStudent));
        when(studentRepository.save(any(Student.class))).thenReturn(validStudent);

        Student updated = studentService.updateStudent(TEST_ID, newFirstName, null, null, null, newEmail);

        assertEquals(newFirstName, updated.getFirstName());
        assertEquals(newEmail, updated.getEmail());
        assertEquals("Петров", updated.getLastName());
        verify(studentRepository, times(1)).save(validStudent);
    }


    @Test
    void deleteStudent_StudentExists_DeletesSuccessfully() {
        when(studentRepository.existsById(TEST_ID)).thenReturn(true);
        doNothing().when(studentRepository).delete(TEST_ID);

        studentService.deleteStudent(TEST_ID);

        verify(studentRepository, times(1)).delete(TEST_ID);
    }

    @Test
    void deleteStudent_StudentNotFound_ThrowsEntityNotFoundException() {
        when(studentRepository.existsById(TEST_ID)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> studentService.deleteStudent(TEST_ID));
        verify(studentRepository, never()).delete(anyLong());
    }
}