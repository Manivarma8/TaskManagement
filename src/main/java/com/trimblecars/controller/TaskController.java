package com.trimblecars.controller;


import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trimblecars.dto.TaskDto;
import com.trimblecars.entity.Task;
import com.trimblecars.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    /** Create new task */
    @PostMapping
    public ResponseEntity<Task> create(@Valid @RequestBody TaskDto dto) {
        Task created = service.createTask(dto);
        return ResponseEntity.ok(created);
    }

    /** Search tasks by title or assigneeId */
    @GetMapping
    public ResponseEntity<List<Task>> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer assigneeId) {
        List<Task> tasks = service.searchTasks(title, assigneeId);
        return ResponseEntity.ok(tasks);
    }

    /** Update existing task */
    @PutMapping("/{id}")
    public ResponseEntity<Task> update(@PathVariable int id, @Valid @RequestBody TaskDto dto) {
        Task updated = service.updateTask(id, dto);
        return ResponseEntity.ok(updated);
    }

    /** Delete task by ID */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    /** Get task by ID */
    @GetMapping("/{id}")
    public ResponseEntity<Task> getById(@PathVariable int id) {
        Task task = service.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    /** Get overdue tasks */
    @GetMapping("/overdue")
    public ResponseEntity<List<Task>> getOverdueTasks() {
        return ResponseEntity.ok(service.getOverdueTasks());
    }

    /** Get tasks by priority */
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<Task>> getByPriority(@PathVariable String priority) {
        return ResponseEntity.ok(service.getTasksByPriority(priority));
    }

    /** Update task status with validation */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Task> updateStatus(@PathVariable int id, @RequestParam String status) {
        return ResponseEntity.ok(service.updateStatus(id, status));
    }

    /** Get user’s task summary */
    @GetMapping("/summary/{userId}")
    public ResponseEntity<?> getUserTaskSummary(@PathVariable int userId) {
        return ResponseEntity.ok(service.getUserTaskSummary(userId));
    }
}
