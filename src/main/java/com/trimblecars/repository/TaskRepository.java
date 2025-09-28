package com.trimblecars.repository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.trimblecars.entity.Task;
import com.trimblecars.enums.TaskPriority;
import com.trimblecars.enums.TaskStatus;

@Repository
public class TaskRepository {
    private final JdbcTemplate jdbc;

    public TaskRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Task> taskRowMapper = (rs, rowNum) -> {
        Task t = new Task();
        t.setId(rs.getInt("id"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setAssigneeId(rs.getObject("assignee_id") != null ? rs.getInt("assignee_id") : null);
        t.setPriority(TaskPriority.valueOf(rs.getString("priority")));
        t.setStatus(TaskStatus.valueOf(rs.getString("status")));

        // MySQL -> Java conversions
        java.sql.Timestamp createdTs = rs.getTimestamp("created_date");
        if (createdTs != null) {
            t.setCreatedDate(createdTs.toInstant().atOffset(java.time.ZoneOffset.UTC));
        }

        java.sql.Date dueDt = rs.getDate("due_date");
        if (dueDt != null) {
            t.setDueDate(dueDt.toLocalDate());
        }

        java.sql.Timestamp completedTs = rs.getTimestamp("completed_at");
        if (completedTs != null) {
            t.setCompletedAt(completedTs.toInstant().atOffset(java.time.ZoneOffset.UTC));
        }

        return t;
    };

    public Task save(Task t) {
        String sql = "INSERT INTO tasks(title,description,assignee_id,priority,status,due_date) " +
                "VALUES (?,?,?,?,?,?) RETURNING id, created_date";
        return jdbc.queryForObject(sql, (rs, rn) -> {
            t.setId(rs.getInt("id"));
            t.setCreatedDate(rs.getObject("created_date", OffsetDateTime.class));
            return t;
        }, t.getTitle(), t.getDescription(), t.getAssigneeId(), t.getPriority().name(),
                t.getStatus().name(), t.getDueDate());
    }

    public Optional<Task> findById(int id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        List<Task> result = jdbc.query(sql, taskRowMapper, id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public List<Task> findAll() {
        return jdbc.query("SELECT * FROM tasks ORDER BY created_date DESC", taskRowMapper);
    }

    public int update(Task t) {
        return jdbc.update("UPDATE tasks SET title=?, description=?, assignee_id=?, priority=?, status=?, due_date=?, completed_at=? WHERE id=?",
                t.getTitle(), t.getDescription(), t.getAssigneeId(), t.getPriority().name(),
                t.getStatus().name(), t.getDueDate(), t.getCompletedAt(), t.getId());
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM tasks WHERE id=?", id);
    }

    public List<Task> search(String title, Integer assigneeId) {
        String sql = "SELECT * FROM tasks WHERE " +
                "(? IS NULL OR title ILIKE ?) " +
                "AND (? IS NULL OR assignee_id = ?)";
        String titlePattern = title == null ? null : "%" + title + "%";
        return jdbc.query(sql, taskRowMapper, title, titlePattern, assigneeId, assigneeId);
    }

    public int countActiveTasksForUser(int userId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM tasks WHERE assignee_id = ? AND status IN ('TODO','IN_PROGRESS')",
                Integer.class, userId);
    }

    public List<Task> findOverdueTasks() {
        return jdbc.query("SELECT * FROM tasks WHERE due_date < CURRENT_DATE AND status != 'DONE'", taskRowMapper);
    }

    public List<Task> findByPriority(String priority) {
        return jdbc.query("SELECT * FROM tasks WHERE priority = ?", taskRowMapper, priority.toUpperCase());
    }
}
