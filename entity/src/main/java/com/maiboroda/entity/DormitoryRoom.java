package com.maiboroda.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@NoArgsConstructor
public class DormitoryRoom {
    private Long id;
    private String roomNumber;
    private int maxCapacity;
    private int currentOccupancy;
    private Long dormitoryId;

    public DormitoryRoom(Long id, String roomNumber, int maxCapacity, Long dormitoryId) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.maxCapacity = maxCapacity;
        this.currentOccupancy = 0;
        this.dormitoryId = dormitoryId;
    }

    public boolean hasAvailableSpace() {
        return currentOccupancy < maxCapacity;
    }

    public int getAvailableSpaces() {
        return maxCapacity - currentOccupancy;
    }
}