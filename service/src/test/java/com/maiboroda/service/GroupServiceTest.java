package com.maiboroda.service;

import com.maiboroda.entity.Group;
import com.maiboroda.entity.Student;
import com.maiboroda.repository.GroupRepository;
import com.maiboroda.repository.StudentRepository;
import com.maiboroda.service.exception.EntityNotFoundException;
import com.maiboroda.service.exception.StudentAlreadyInGroupException;
import com.maiboroda.service.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GroupServiceTest {

    @Mock
    private GroupRepository groupRepository;
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private GroupService groupService;

    private Group testGroup;
    private Student testStudent;
    private final Long GROUP_ID = 10L;
    private final Long STUDENT_ID = 1L;

    @BeforeEach
    void setUp() {
        testGroup = new Group(GROUP_ID, "ІПЗ-24", 2, "121", "ФКНТ");
        testStudent = new Student();
        testStudent.setId(STUDENT_ID);
    }

    @Test
    void addStudentToGroup_ValidIds_Success() {
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));
        when(groupRepository.findById(GROUP_ID)).thenReturn(Optional.of(testGroup));

        groupService.addStudentToGroup(STUDENT_ID, GROUP_ID);

        assertEquals(GROUP_ID, testStudent.getGroupId());
        verify(studentRepository, times(1)).save(testStudent);
    }

    @Test
    void addStudentToGroup_StudentNotFound_ThrowsException() {
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> groupService.addStudentToGroup(STUDENT_ID, GROUP_ID));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void addStudentToGroup_StudentAlreadyInSameGroup_ThrowsException() {
        testStudent.setGroupId(GROUP_ID);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));
        when(groupRepository.findById(GROUP_ID)).thenReturn(Optional.of(testGroup));

        assertThrows(StudentAlreadyInGroupException.class,
                () -> groupService.addStudentToGroup(STUDENT_ID, GROUP_ID));
        verify(studentRepository, never()).save(any(Student.class));
    }


    @Test
    void removeStudentFromGroup_StudentInGroup_Success() {
        testStudent.setGroupId(GROUP_ID);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));

        groupService.removeStudentFromGroup(STUDENT_ID);

        assertNull(testStudent.getGroupId());
        verify(studentRepository, times(1)).save(testStudent);
    }

    @Test
    void removeStudentFromGroup_StudentNotInGroup_ThrowsException() {
        testStudent.setGroupId(null);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));

        assertThrows(ValidationException.class,
                () -> groupService.removeStudentFromGroup(STUDENT_ID));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void deleteGroup_GroupExistsWithStudents_RemovesStudentsAndDeletesGroup() {
        testStudent.setGroupId(GROUP_ID);
        List<Student> studentsInGroup = List.of(testStudent);
        when(groupRepository.existsById(GROUP_ID)).thenReturn(true);
        when(studentRepository.findByGroupId(GROUP_ID)).thenReturn(studentsInGroup);

        groupService.deleteGroup(GROUP_ID);

        assertNull(testStudent.getGroupId());
        verify(studentRepository, times(1)).findByGroupId(GROUP_ID);
        verify(studentRepository, times(1)).save(testStudent);
        verify(groupRepository, times(1)).delete(GROUP_ID);
    }

    @Test
    void createGroup_InvalidCourse_ThrowsValidationException() {
        assertThrows(ValidationException.class, () ->
                groupService.createGroup("ІПЗ-24", 7, "121", "ФКНТ"));
        verify(groupRepository, never()).save(any(Group.class));
    }
}