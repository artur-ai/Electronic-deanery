package com.maiboroda.service.exception;

public class StudentAlreadyInGroupException extends RuntimeException {
    public StudentAlreadyInGroupException(String message) {
        super(message);
    }

    public StudentAlreadyInGroupException(Long studentId, String groupName) {
        super(String.format("Student with id %d is already in group %s",
                studentId, groupName));
    }
}