package com.maiboroda.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Student {
    private Long id;
    private String firstName;
    private String lastName;
    private String middleName;
    private String studentId;
    private LocalDate birthDate;
    private String phoneNumber;
    private String email;
    private Long groupId;
    private Long dormitoryRoomId;

    public Student(Long id, String firstName, String lastName, String middleName,
                   String studentId, LocalDate birthDate, String phoneNumber, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.studentId = studentId;
        this.birthDate = birthDate;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    public String getFullName() {
        return lastName + " " + firstName +
                (middleName != null && !middleName.isEmpty() ? " " + middleName : "");
    }


}
