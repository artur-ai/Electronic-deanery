package com.maiboroda.controller;

import com.maiboroda.entity.Group;
import com.maiboroda.service.GroupService;

import java.util.List;
import java.util.Scanner;

public class GroupController {
    private final GroupService groupService;
    private final Scanner scanner;

    public GroupController(GroupService groupService, Scanner scanner) {
        this.groupService = groupService;
        this.scanner = scanner;
    }

    public void handleGroupMenu() {
        System.out.println("\n========== GROUP MANAGEMENT ==========");
        System.out.println("1. Add Group");
        System.out.println("2. View All Groups");
        System.out.println("3. View Group by ID");
        System.out.println("4. Update Group");
        System.out.println("5. Delete Group");
        System.out.println("6. Add Student to Group");
        System.out.println("7. Remove Student from Group");
        System.out.println("8. View Groups by Course");
        System.out.println("0. Back to Main Menu");
        System.out.print("\nEnter your choice: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                addGroup();
                break;
            case "2":
                viewAllGroups();
                break;
            case "3":
                viewGroupById();
                break;
            case "4":
                updateGroup();
                break;
            case "5":
                deleteGroup();
                break;
            case "6":
                addStudentToGroup();
                break;
            case "7":
                removeStudentFromGroup();
                break;
            case "8":
                viewGroupsByCourse();
                break;
            case "0":
                break;
            default:
                System.out.println("\nInvalid choice.");
        }
    }

    private void addGroup() {
        System.out.println("\n--- Add New Group ---");

        System.out.print("Group Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Course (1-6): ");
        int course = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Specialty: ");
        String specialty = scanner.nextLine().trim();

        System.out.print("Faculty: ");
        String faculty = scanner.nextLine().trim();

        Group group = groupService.createGroup(name, course, specialty, faculty);

        System.out.println("\nGroup created successfully!");
        printGroup(group);
    }

    private void viewAllGroups() {
        System.out.println("\n--- All Groups ---");
        List<Group> groups = groupService.getAllGroups();

        if (groups.isEmpty()) {
            System.out.println("No groups found.");
        } else {
            groups.forEach(this::printGroup);
        }
    }

    private void viewGroupById() {
        System.out.print("\nEnter Group ID: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        Group group = groupService.getGroupById(id);
        printGroup(group);
    }

    private void updateGroup() {
        System.out.print("\nEnter Group ID to update: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        Group group = groupService.getGroupById(id);
        System.out.println("\nCurrent data:");
        printGroup(group);

        System.out.println("\nEnter new data (leave empty to keep current):");

        System.out.print("Group Name [" + group.getName() + "]: ");
        String name = scanner.nextLine().trim();

        System.out.print("Course [" + group.getCourse() + "]: ");
        String courseStr = scanner.nextLine().trim();
        int course = courseStr.isEmpty() ? 0 : Integer.parseInt(courseStr);

        System.out.print("Specialty [" + group.getSpecialty() + "]: ");
        String specialty = scanner.nextLine().trim();

        System.out.print("Faculty [" + group.getFaculty() + "]: ");
        String faculty = scanner.nextLine().trim();

        Group updated = groupService.updateGroup(id,
                name.isEmpty() ? null : name,
                course,
                specialty.isEmpty() ? null : specialty,
                faculty.isEmpty() ? null : faculty);

        System.out.println("\nGroup updated successfully!");
        printGroup(updated);
    }

    private void deleteGroup() {
        System.out.print("\nEnter Group ID to delete: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        Group group = groupService.getGroupById(id);
        System.out.println("\nGroup to delete:");
        printGroup(group);

        System.out.print("\nAre you sure? (yes/no): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("yes")) {
            groupService.deleteGroup(id);
            System.out.println("\nGroup deleted successfully!");
        } else {
            System.out.println("\nDeletion cancelled.");
        }
    }

    private void addStudentToGroup() {
        System.out.print("\nEnter Student ID: ");
        Long studentId = Long.parseLong(scanner.nextLine().trim());

        System.out.print("Enter Group ID: ");
        Long groupId = Long.parseLong(scanner.nextLine().trim());

        groupService.addStudentToGroup(studentId, groupId);
        System.out.println("\nStudent added to group successfully!");
    }

    private void removeStudentFromGroup() {
        System.out.print("\nEnter Student ID: ");
        Long studentId = Long.parseLong(scanner.nextLine().trim());

        groupService.removeStudentFromGroup(studentId);
        System.out.println("\nStudent removed from group successfully!");
    }

    private void viewGroupsByCourse() {
        System.out.print("\nEnter Course (1-6): ");
        int course = Integer.parseInt(scanner.nextLine().trim());

        List<Group> groups = groupService.getGroupsByCourse(course);

        if (groups.isEmpty()) {
            System.out.println("No groups found for course " + course);
        } else {
            System.out.println("\n--- Groups for Course " + course + " ---");
            groups.forEach(this::printGroup);
        }
    }

    private void printGroup(Group group) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ID: " + group.getId());
        System.out.println("Name: " + group.getName());
        System.out.println("Course: " + group.getCourse());
        System.out.println("Specialty: " + group.getSpecialty());
        System.out.println("Faculty: " + group.getFaculty());
        System.out.println("=".repeat(50));
    }
}