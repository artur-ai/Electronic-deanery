package com.maiboroda.service;

import com.maiboroda.entity.Dormitory;
import com.maiboroda.entity.DormitoryRoom;
import com.maiboroda.entity.Student;
import com.maiboroda.repository.DormitoryRepository;
import com.maiboroda.repository.DormitoryRoomRepository;
import com.maiboroda.repository.StudentRepository;
import com.maiboroda.service.exception.EntityNotFoundException;
import com.maiboroda.service.exception.RoomCapacityExceededException;
import com.maiboroda.service.exception.ValidationException;

import java.util.List;

public class DormitoryService {
    private final DormitoryRepository dormitoryRepository;
    private final DormitoryRoomRepository roomRepository;
    private final StudentRepository studentRepository;

    public DormitoryService(DormitoryRepository dormitoryRepository,
                            DormitoryRoomRepository roomRepository,
                            StudentRepository studentRepository) {
        this.dormitoryRepository = dormitoryRepository;
        this.roomRepository = roomRepository;
        this.studentRepository = studentRepository;
    }

    public Dormitory createDormitory(String number, String address) {
        validateDormitoryData(number, address);

        Dormitory dormitory = new Dormitory(null, number, address);
        return dormitoryRepository.save(dormitory);
    }

    public Dormitory updateDormitory(Long id, String number, String address) {
        Dormitory dormitory = getDormitoryById(id);

        if (number != null && !number.isEmpty()) {
            dormitory.setNumber(number);
        }
        if (address != null && !address.isEmpty()) {
            dormitory.setAddress(address);
        }

        return dormitoryRepository.save(dormitory);
    }

    public void deleteDormitory(Long id) {
        if (!dormitoryRepository.existsById(id)) {
            throw new EntityNotFoundException("Dormitory", id);
        }

        List<DormitoryRoom> rooms = roomRepository.findByDormitoryId(id);
        for (DormitoryRoom room : rooms) {
            roomRepository.delete(room.getId());
        }

        dormitoryRepository.delete(id);
    }

    public Dormitory getDormitoryById(Long id) {
        return dormitoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Dormitory", id));
    }

    public List<Dormitory> getAllDormitories() {
        return dormitoryRepository.findAll();
    }

    public DormitoryRoom createRoom(Long dormitoryId, String roomNumber, int maxCapacity) {
        validateRoomData(roomNumber, maxCapacity);

        Dormitory dormitory = getDormitoryById(dormitoryId);

        DormitoryRoom room = new DormitoryRoom(null, roomNumber, maxCapacity, dormitoryId);
        return roomRepository.save(room);
    }

    public void deleteRoom(Long roomId) {
        DormitoryRoom room = getRoomById(roomId);

        if (room.getCurrentOccupancy() > 0) {
            throw new ValidationException("Cannot delete room with residents");
        }

        roomRepository.delete(roomId);
    }

    public DormitoryRoom getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DormitoryRoom", id));
    }

    public List<DormitoryRoom> getRoomsByDormitory(Long dormitoryId) {
        return roomRepository.findByDormitoryId(dormitoryId);
    }

    public List<DormitoryRoom> getAvailableRooms() {
        return roomRepository.findAvailableRooms();
    }

    public void assignStudentToRoom(Long studentId, Long roomId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student", studentId));
        DormitoryRoom room = getRoomById(roomId);

        if (!room.hasAvailableSpace()) {
            throw new RoomCapacityExceededException(room.getRoomNumber(), room.getMaxCapacity());
        }

        if (student.getDormitoryRoomId() != null) {
            removeStudentFromRoom(studentId);
        }

        student.setDormitoryRoomId(roomId);
        room.setCurrentOccupancy(room.getCurrentOccupancy() + 1);

        studentRepository.save(student);
        roomRepository.save(room);
    }

    public void removeStudentFromRoom(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student", studentId));

        if (student.getDormitoryRoomId() == null) {
            throw new ValidationException("Student is not assigned to any room");
        }

        DormitoryRoom room = getRoomById(student.getDormitoryRoomId());
        room.setCurrentOccupancy(Math.max(0, room.getCurrentOccupancy() - 1));

        student.setDormitoryRoomId(null);

        studentRepository.save(student);
        roomRepository.save(room);
    }

    private void validateDormitoryData(String number, String address) {
        if (number == null || number.trim().isEmpty()) {
            throw new ValidationException("Dormitory number cannot be empty");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new ValidationException("Address cannot be empty");
        }
    }

    private void validateRoomData(String roomNumber, int maxCapacity) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new ValidationException("Room number cannot be empty");
        }
        if (maxCapacity < 1) {
            throw new ValidationException("Max capacity must be at least 1");
        }
        if (maxCapacity > 10) {
            throw new ValidationException("Max capacity cannot exceed 10");
        }
    }
}