package com.maiboroda.controller;

import com.maiboroda.entity.Student;
import com.maiboroda.service.StudentService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class StudentController {
    private final StudentService studentService;
    private final Scanner scanner;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public StudentController(StudentService studentService, Scanner scanner) {
        this.studentService = studentService;
        this.scanner = scanner;
    }

    public void handleStudentMenu() {
        System.out.println("\n========== STUDENT MANAGEMENT ==========");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. View Student by ID");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. View Students by Group");
        System.out.println("7. View Students without Dormitory");
        System.out.println("0. Back to Main Menu");
        System.out.print("\nEnter your choice: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                addStudent();
                break;
            case "2":
                viewAllStudents();
                break;
            case "3":
                viewStudentById();
                break;
            case "4":
                updateStudent();
                break;
            case "5":
                deleteStudent();
                break;
            case "6":
                viewStudentsByGroup();
                break;
            case "7":
                viewStudentsWithoutDormitory();
                break;
            case "0":
                break;
            default:
                System.out.println("\nInvalid choice.");
        }
    }

    private void addStudent() {
        System.out.println("\n--- Add New Student ---");

        System.out.print("First Name: ");
        String firstName = scanner.nextLine().trim();

        System.out.print("Last Name: ");
        String lastName = scanner.nextLine().trim();

        System.out.print("Middle Name (optional): ");
        String middleName = scanner.nextLine().trim();
        if (middleName.isEmpty()) middleName = null;

        System.out.print("Student ID: ");
        String studentId = scanner.nextLine().trim();

        System.out.print("Birth Date (yyyy-MM-dd): ");
        LocalDate birthDate = LocalDate.parse(scanner.nextLine().trim(), dateFormatter);

        System.out.print("Phone Number: ");
        String phoneNumber = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        Student student = studentService.createStudent(firstName, lastName, middleName,
                studentId, birthDate, phoneNumber, email);

        System.out.println("\nStudent created successfully!");
        printStudent(student);
    }

    private void viewAllStudents() {
        System.out.println("\n--- All Students ---");
        List<Student> students = studentService.getAllStudents();

        if (students.isEmpty()) {
            System.out.println("No students found.");
        } else {
            students.forEach(this::printStudent);
        }
    }

    private void viewStudentById() {
        System.out.print("\nEnter Student ID: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        Student student = studentService.getStudentById(id);
        printStudent(student);
    }

    private void updateStudent() {
        System.out.print("\nEnter Student ID to update: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        Student student = studentService.getStudentById(id);
        System.out.println("\nCurrent data:");
        printStudent(student);

        System.out.println("\nEnter new data (leave empty to keep current):");

        System.out.print("First Name [" + student.getFirstName() + "]: ");
        String firstName = scanner.nextLine().trim();

        System.out.print("Last Name [" + student.getLastName() + "]: ");
        String lastName = scanner.nextLine().trim();

        System.out.print("Middle Name [" + student.getMiddleName() + "]: ");
        String middleName = scanner.nextLine().trim();

        System.out.print("Phone Number [" + student.getPhoneNumber() + "]: ");
        String phoneNumber = scanner.nextLine().trim();

        System.out.print("Email [" + student.getEmail() + "]: ");
        String email = scanner.nextLine().trim();

        Student updated = studentService.updateStudent(id,
                firstName.isEmpty() ? null : firstName,
                lastName.isEmpty() ? null : lastName,
                middleName.isEmpty() ? null : middleName,
                phoneNumber.isEmpty() ? null : phoneNumber,
                email.isEmpty() ? null : email);

        System.out.println("\nStudent updated successfully!");
        printStudent(updated);
    }

    private void deleteStudent() {
        System.out.print("\nEnter Student ID to delete: ");
        Long id = Long.parseLong(scanner.nextLine().trim());

        Student student = studentService.getStudentById(id);
        System.out.println("\nStudent to delete:");
        printStudent(student);

        System.out.print("\nAre you sure? (yes/no): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("yes")) {
            studentService.deleteStudent(id);
            System.out.println("\nStudent deleted successfully!");
        } else {
            System.out.println("\nDeletion cancelled.");
        }
    }

    private void viewStudentsByGroup() {
        System.out.print("\nEnter Group ID: ");
        Long groupId = Long.parseLong(scanner.nextLine().trim());

        List<Student> students = studentService.getStudentsByGroup(groupId);

        if (students.isEmpty()) {
            System.out.println("No students found in this group.");
        } else {
            System.out.println("\n--- Students in Group " + groupId + " ---");
            students.forEach(this::printStudent);
        }
    }

    private void viewStudentsWithoutDormitory() {
        System.out.println("\n--- Students Without Dormitory ---");
        List<Student> students = studentService.getStudentsWithoutDormitory();

        if (students.isEmpty()) {
            System.out.println("All students are assigned to dormitories.");
        } else {
            students.forEach(this::printStudent);
        }
    }

    private void printStudent(Student student) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ID: " + student.getId());
        System.out.println("Name: " + student.getFullName());
        System.out.println("Student ID: " + student.getStudentId());
        System.out.println("Birth Date: " + student.getBirthDate());
        System.out.println("Phone: " + student.getPhoneNumber());
        System.out.println("Email: " + student.getEmail());
        System.out.println("Group ID: " + (student.getGroupId() != null ? student.getGroupId() : "Not assigned"));
        System.out.println("Dormitory Room ID: " + (student.getDormitoryRoomId() != null ? student.getDormitoryRoomId() : "Not assigned"));
        System.out.println("=".repeat(50));
    }
}