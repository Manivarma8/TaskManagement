package com.trimblecars.entity;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.trimblecars.enums.TaskPriority;
import com.trimblecars.enums.TaskStatus;


import lombok.Data;

@Data
public class Task {
    private Integer id;
    private String title;
    private String description;
    private Integer assigneeId;
    private TaskPriority priority;
    private TaskStatus status;
    private OffsetDateTime createdDate;
    private LocalDate dueDate;
    private OffsetDateTime completedAt;
}
