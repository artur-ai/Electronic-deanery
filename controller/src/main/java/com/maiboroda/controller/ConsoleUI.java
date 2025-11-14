package com.maiboroda.controller;

import com.maiboroda.service.DormitoryService;
import com.maiboroda.service.GroupService;
import com.maiboroda.service.StudentService;

import java.util.Scanner;

public class ConsoleUI {
    private final Scanner scanner;
    private final StudentController studentController;
    private final GroupController groupController;
    private final DormitoryController dormitoryController;

    public ConsoleUI(StudentService studentService,
                     GroupService groupService,
                     DormitoryService dormitoryService) {
        this.scanner = new Scanner(System.in);
        this.studentController = new StudentController(studentService, scanner);
        this.groupController = new GroupController(groupService, scanner);
        this.dormitoryController = new DormitoryController(dormitoryService, scanner);
    }

    public void start() {
        System.out.println("===========================================");
        System.out.println("  Electronic Deanery Management System");
        System.out.println("===========================================\n");

        boolean running = true;
        while (running) {
            displayMainMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        studentController.handleStudentMenu();
                        break;
                    case "2":
                        groupController.handleGroupMenu();
                        break;
                    case "3":
                        dormitoryController.handleDormitoryMenu();
                        break;
                    case "0":
                        running = false;
                        System.out.println("\nExiting system. Goodbye!");
                        break;
                    default:
                        System.out.println("\nInvalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.err.println("\nError: " + e.getMessage());
            }

            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private void displayMainMenu() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Student Management");
        System.out.println("2. Group Management");
        System.out.println("3. Dormitory Management");
        System.out.println("0. Exit");
        System.out.print("\nEnter your choice: ");
    }
}