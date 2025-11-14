package com.maiboroda.controller;

import com.maiboroda.entity.Dormitory;
import com.maiboroda.entity.DormitoryRoom;
import com.maiboroda.entity.Student;
import com.maiboroda.service.DormitoryService;

import java.util.List;
import java.util.Scanner;

public class DormitoryController {
    private final DormitoryService dormitoryService;
    private final Scanner scanner;

    public DormitoryController(DormitoryService dormitoryService, Scanner scanner) {
        this.dormitoryService = dormitoryService;
        this.scanner = scanner;
    }

    public void handleDormitoryMenu() {
        System.out.println("\n========== DORMITORY MANAGEMENT ==========");
        System.out.println("1. Add Dormitory");
        System.out.println("2. View All Dormitories");
        System.out.println("3. Update Dormitory");
        System.out.println("4. Delete Dormitory");
        System.out.println("5. Add Room to Dormitory");
        System.out.println("6. View Rooms by Dormitory");
        System.out.println("7. View Available Rooms");
        System.out.println("8. Assign Student to Room");
        System.out.println("9. Remove Student from Room");
        System.out.println("0. Back to Main Menu");
        System.out.print("\nEnter your choice: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                addDormitory();
                break;
            case "2":
                viewAllDormitories();
                break;
            case "3":
                updateDormitory();
                break;
            case "4":
                deleteDormitory();
                break;
            case "5":
                addRoom();
                break;
            case "6":
                viewRoomsByDormitory();
                break;
            case "7":
                viewAvailableRooms();
                break;
            case "8":
                assignStudentToRoom();
                break;
            case "9":
                removeStudentFromRoom();
                break;
            case "0":
                break;
            default:
                System.out.println("\nInvalid choice.");
        }
    }

    private void addDormitory() {
        System.out.println("\n--- Add New Dormitory ---");

        System.out.print("Dormitory Number: ");
        String number = scanner.nextLine().trim();

        System.out.print("Address: ");
        String address = scanner.nextLine().trim();

        Dormitory dormitory = dormitoryService.createDormitory(number, address);

        System.out.println("\nDormitory created successfully!");
        printDormitory(dormitory);
    }

    private void viewAllDormitories() {
        System.out.println("\n--- All Dormitories ---");
        List<Dormitory> dormitories = dormitoryService.getAllDormitories();

        if (dormitories.isEmpty()) {
            System.out.println("No dormitories found.");
        } else {
            dormitories.forEach(this::printDormitory);
        }
    }

    private void updateDormitory() {
        System.out.print("\nEnter Dormitory ID to update: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        Dormitory dormitory = dormitoryService.getDormitoryById(id);
        System.out.println("\nCurrent data:");
        printDormitory(dormitory);

        System.out.println("\nEnter new data (leave empty to keep current):");

        System.out.print("Number [" + dormitory.getNumber() + "]: ");
        String number = scanner.nextLine().trim();

        System.out.print("Address [" + dormitory.getAddress() + "]: ");
        String address = scanner.nextLine().trim();

        Dormitory updated = dormitoryService.updateDormitory(id,
                number.isEmpty() ? null : number,
                address.isEmpty() ? null : address);

        System.out.println("\nDormitory updated successfully!");
        printDormitory(updated);
    }

    private void deleteDormitory() {
        System.out.print("\nEnter Dormitory ID to delete: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        Dormitory dormitory = dormitoryService.getDormitoryById(id);
        System.out.println("\nDormitory to delete:");
        printDormitory(dormitory);

        System.out.print("\nAre you sure? (yes/no): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("yes")) {
            dormitoryService.deleteDormitory(id);
            System.out.println("\nDormitory deleted successfully!");
        } else {
            System.out.println("\nDeletion cancelled.");
        }
    }

    private void addRoom() {
        System.out.println("\n--- Add New Room ---");

        System.out.print("Dormitory ID: ");
        Long dormitoryId = Long.parseLong(scanner.nextLine().trim());

        System.out.print("Room Number: ");
        String roomNumber = scanner.nextLine().trim();

        System.out.print("Max Capacity: ");
        int maxCapacity = Integer.parseInt(scanner.nextLine().trim());

        DormitoryRoom room = dormitoryService.createRoom(dormitoryId, roomNumber, maxCapacity);

        System.out.println("\nRoom created successfully!");
        printRoom(room);
    }

    private void viewRoomsByDormitory() {
        System.out.print("\nEnter Dormitory ID: ");
        Long dormitoryId = Long.parseLong(scanner.nextLine().trim());

        List<DormitoryRoom> rooms = dormitoryService.getRoomsByDormitory(dormitoryId);

        if (rooms.isEmpty()) {
            System.out.println("No rooms found in this dormitory.");
        } else {
            System.out.println("\n--- Rooms in Dormitory " + dormitoryId + " ---");
            rooms.forEach(this::printRoom);
        }
    }

    private void viewAvailableRooms() {
        System.out.println("\n--- Available Rooms ---");
        List<DormitoryRoom> rooms = dormitoryService.getAvailableRooms();

        if (rooms.isEmpty()) {
            System.out.println("No available rooms.");
        } else {
            rooms.forEach(this::printRoom);
        }
    }

    private void assignStudentToRoom() {
        System.out.print("\nEnter Student ID: ");
        Long studentId = Long.parseLong(scanner.nextLine().trim());

        System.out.print("Enter Room ID: ");
        Long roomId = Long.parseLong(scanner.nextLine().trim());

        dormitoryService.assignStudentToRoom(studentId, roomId);
        System.out.println("\nStudent assigned to room successfully!");
    }

    private void removeStudentFromRoom() {
        System.out.print("\nEnter Student ID: ");
        Long studentId = Long.parseLong(scanner.nextLine().trim());

        dormitoryService.removeStudentFromRoom(studentId);
        System.out.println("\nStudent removed from room successfully!");
    }

    private void printDormitory(Dormitory dormitory) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ID: " + dormitory.getId());
        System.out.println("Number: " + dormitory.getNumber());
        System.out.println("Address: " + dormitory.getAddress());
        System.out.println("=".repeat(50));
    }

    private void printRoom(DormitoryRoom room) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ID: " + room.getId());
        System.out.println("Room Number: " + room.getRoomNumber());
        System.out.println("Max Capacity: " + room.getMaxCapacity());
        System.out.println("Current Occupancy: " + room.getCurrentOccupancy());
        System.out.println("Available Spaces: " + room.getAvailableSpaces());
        System.out.println("Dormitory ID: " + room.getDormitoryId());
        System.out.println("=".repeat(50));
    }
}