package com.maiboroda.service.exception;

public class RoomCapacityExceededException extends RuntimeException {
    public RoomCapacityExceededException(String message) {
        super(message);
    }

    public RoomCapacityExceededException(String roomNumber, int maxCapacity) {
        super(String.format("Room %s has reached maximum capacity of %d students",
                roomNumber, maxCapacity));
    }
}