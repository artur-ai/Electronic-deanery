package com.maiboroda.service;

import com.maiboroda.entity.DormitoryRoom;
import com.maiboroda.entity.Student;
import com.maiboroda.repository.DormitoryRepository;
import com.maiboroda.repository.DormitoryRoomRepository;
import com.maiboroda.repository.StudentRepository;
import com.maiboroda.service.exception.EntityNotFoundException;
import com.maiboroda.service.exception.RoomCapacityExceededException;
import com.maiboroda.service.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DormitoryServiceTest {

    @Mock
    private DormitoryRepository dormitoryRepository;
    @Mock
    private DormitoryRoomRepository roomRepository;
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private DormitoryService dormitoryService;

    private Student testStudent;
    private DormitoryRoom testRoom;
    private final Long STUDENT_ID = 1L;
    private final Long ROOM_ID = 20L;
    private final Long DORM_ID = 10L;

    @BeforeEach
    void setUp() {
        testStudent = new Student();
        testStudent.setId(STUDENT_ID);
        testRoom = new DormitoryRoom(ROOM_ID, "101", 2, DORM_ID);
    }

    @Test
    void assignStudentToRoom_RoomHasSpace_Success() {
        testRoom.setCurrentOccupancy(1);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(testRoom));

        dormitoryService.assignStudentToRoom(STUDENT_ID, ROOM_ID);

        assertEquals(ROOM_ID, testStudent.getDormitoryRoomId());
        assertEquals(2, testRoom.getCurrentOccupancy());
        verify(studentRepository, times(1)).save(testStudent);
        verify(roomRepository, times(1)).save(testRoom);
    }

    @Test
    void assignStudentToRoom_RoomFull_ThrowsException() {
        testRoom.setCurrentOccupancy(2);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(testRoom));

        assertThrows(RoomCapacityExceededException.class,
                () -> dormitoryService.assignStudentToRoom(STUDENT_ID, ROOM_ID));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void assignStudentToRoom_StudentReassigned_RemovesFromOldRoomAndAssignsToNew() {
        Long OLD_ROOM_ID = 21L;
        DormitoryRoom oldRoom = new DormitoryRoom(OLD_ROOM_ID, "102", 3, DORM_ID);
        oldRoom.setCurrentOccupancy(3);
        testStudent.setDormitoryRoomId(OLD_ROOM_ID);

        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(testRoom));
        when(roomRepository.findById(OLD_ROOM_ID)).thenReturn(Optional.of(oldRoom));

        dormitoryService.assignStudentToRoom(STUDENT_ID, ROOM_ID);

        assertEquals(ROOM_ID, testStudent.getDormitoryRoomId());
        assertEquals(2, oldRoom.getCurrentOccupancy());
        assertEquals(1, testRoom.getCurrentOccupancy());
        verify(studentRepository, times(2)).save(any(Student.class));
        verify(roomRepository, times(2)).save(any(DormitoryRoom.class));
    }

    @Test
    void assignStudentToRoom_StudentNotFound_ThrowsException() {
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> dormitoryService.assignStudentToRoom(STUDENT_ID, ROOM_ID));
    }

    @Test
    void assignStudentToRoom_RoomNotFound_ThrowsException() {
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> dormitoryService.assignStudentToRoom(STUDENT_ID, ROOM_ID));
    }

    @Test
    void removeStudentFromRoom_StudentAssigned_Success() {
        testStudent.setDormitoryRoomId(ROOM_ID);
        testRoom.setCurrentOccupancy(2);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(testRoom));

        dormitoryService.removeStudentFromRoom(STUDENT_ID);

        assertNull(testStudent.getDormitoryRoomId());
        assertEquals(1, testRoom.getCurrentOccupancy());
        verify(studentRepository, times(1)).save(testStudent);
        verify(roomRepository, times(1)).save(testRoom);
    }

    @Test
    void removeStudentFromRoom_StudentNotAssigned_ThrowsException() {
        testStudent.setDormitoryRoomId(null);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(testStudent));

        assertThrows(ValidationException.class,
                () -> dormitoryService.removeStudentFromRoom(STUDENT_ID));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void removeStudentFromRoom_StudentNotFound_ThrowsException() {
        when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> dormitoryService.removeStudentFromRoom(STUDENT_ID));
    }

    @Test
    void deleteRoom_RoomEmpty_Success() {
        testRoom.setCurrentOccupancy(0);
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(testRoom));

        dormitoryService.deleteRoom(ROOM_ID);

        verify(roomRepository, times(1)).delete(ROOM_ID);
    }

    @Test
    void deleteRoom_RoomHasResidents_ThrowsException() {
        testRoom.setCurrentOccupancy(1);
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(testRoom));

        assertThrows(ValidationException.class, () -> dormitoryService.deleteRoom(ROOM_ID));
        verify(roomRepository, never()).delete(anyLong());
    }

    @Test
    void deleteRoom_RoomNotFound_ThrowsException() {
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> dormitoryService.deleteRoom(ROOM_ID));
    }
}