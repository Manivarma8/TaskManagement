package com.trimblecars.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TaskDto {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "AssigneeId is required")
    private Integer assigneeId;

    @NotNull(message = "Priority is required")
    private String priority;   // LOW, MEDIUM, HIGH

    @NotNull(message = "Status is required")
    private String status;     // TODO, IN_PROGRESS, DONE

    private LocalDate createdDate = LocalDate.now();

    @FutureOrPresent(message = "Due date must be today or future")
    private LocalDate dueDate;

    // Getters & Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Integer assigneeId) { this.assigneeId = assigneeId; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}