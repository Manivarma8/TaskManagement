package com.trimblecars.entity;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.trimblecars.enums.TaskPriority;
import com.trimblecars.enums.TaskStatus;

import lombok.Data;


@Data
public class User {
    private Integer id;
    private String name;
    private String email;
    private String department;
}
