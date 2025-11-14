package com.maiboroda.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class Group {
    private Long id;
    private String name;
    private int course;
    private String specialty;
    private String faculty;

}