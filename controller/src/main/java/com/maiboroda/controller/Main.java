package com.maiboroda.controller;


import com.maiboroda.repository.DormitoryRepository;
import com.maiboroda.repository.DormitoryRoomRepository;
import com.maiboroda.repository.GroupRepository;
import com.maiboroda.repository.StudentRepository;
import com.maiboroda.service.DormitoryService;
import com.maiboroda.service.GroupService;
import com.maiboroda.service.StudentService;

public class Main {
    public static void main(String[] args) {
        StudentRepository studentRepository = new StudentRepository();
        GroupRepository groupRepository = new GroupRepository();
        DormitoryRepository dormitoryRepository = new DormitoryRepository();
        DormitoryRoomRepository roomRepository = new DormitoryRoomRepository();

        StudentService studentService = new StudentService(studentRepository);
        GroupService groupService = new GroupService(groupRepository, studentRepository);
        DormitoryService dormitoryService = new DormitoryService(
                dormitoryRepository, roomRepository, studentRepository);

        ConsoleUI consoleUI = new ConsoleUI(studentService, groupService, dormitoryService);
        consoleUI.start();
    }
}