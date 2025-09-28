package com.trimblecars.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.trimblecars.dto.TaskDto;
import com.trimblecars.entity.Task;
import com.trimblecars.enums.TaskPriority;
import com.trimblecars.enums.TaskStatus;
import com.trimblecars.repository.TaskRepository;

@Service
public class TaskService {
    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public Task createTask(TaskDto dto) {
        if (dto.getAssigneeId() != null &&
                repo.countActiveTasksForUser(dto.getAssigneeId()) >= 5) {
            throw new IllegalStateException("User already has maximum 5 active tasks.");
        }

        Task t = mapDtoToEntity(dto);
        return repo.save(t);
    }

    public Task updateTask(int id, TaskDto dto) {
        Task existing = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found"));

        existing.setTitle(dto.getTitle());
        existing.setDescription(dto.getDescription());
        existing.setAssigneeId(dto.getAssigneeId());
        existing.setPriority(TaskPriority.valueOf(dto.getPriority().toUpperCase()));
        existing.setStatus(TaskStatus.valueOf(dto.getStatus().toUpperCase()));
        existing.setDueDate(dto.getDueDate());

        if (existing.getStatus() == TaskStatus.DONE) {
            existing.setCompletedAt(OffsetDateTime.now());
        }

        repo.update(existing);
        return existing;
    }

    public Task getTaskById(int id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found"));
    }

    public void deleteTask(int id) {
        repo.delete(id);
    }

    public List<Task> searchTasks(String title, Integer assigneeId) {
        return repo.search(title, assigneeId);
    }

    public List<Task> getOverdueTasks() {
        return repo.findOverdueTasks();
    }

    public List<Task> getTasksByPriority(String priority) {
        return repo.findByPriority(priority);
    }

    public Task updateStatus(int id, String status) {
        Task existing = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found"));
        TaskStatus newStatus = TaskStatus.valueOf(status.toUpperCase());

        if (existing.getStatus() == TaskStatus.DONE && newStatus != TaskStatus.DONE) {
            throw new IllegalStateException("Cannot move task from DONE back to TODO/IN_PROGRESS");
        }

        existing.setStatus(newStatus);
        if (newStatus == TaskStatus.DONE) {
            existing.setCompletedAt(OffsetDateTime.now());
        }

        repo.update(existing);
        return existing;
    }

    public Map<String, Object> getUserTaskSummary(int userId) {
        List<Task> all = repo.search(null, userId);
        long completed = all.stream().filter(t -> t.getStatus() == TaskStatus.DONE).count();
        long pending = all.stream().filter(t -> t.getStatus() != TaskStatus.DONE).count();

        return Map.of(
                "totalTasks", all.size(),
                "completedTasks", completed,
                "pendingTasks", pending
        );
    }

    private Task mapDtoToEntity(TaskDto dto) {
        Task t = new Task();
        t.setTitle(dto.getTitle());
        t.setDescription(dto.getDescription());
        t.setAssigneeId(dto.getAssigneeId());
        t.setPriority(TaskPriority.valueOf(dto.getPriority().toUpperCase()));
        t.setStatus(TaskStatus.valueOf(dto.getStatus().toUpperCase()));
        t.setDueDate(dto.getDueDate());
        return t;
    }
}
