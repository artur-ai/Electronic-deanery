package com.maiboroda.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class Dormitory {
    private Long id;
    private String number;
    private String address;
}