package com.example.todoapp.dao;

import com.example.todoapp.model.Priority;
import com.example.todoapp.model.Status;
import com.example.todoapp.model.Task;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TaskDao {
    private static final DateTimeFormatter DT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter D = DateTimeFormatter.ISO_LOCAL_DATE;

    public TaskDao() {
        Db.init();
    }

    public List<Task> listByCreatedDesc() {
        String sql = "SELECT * FROM tasks ORDER BY created_date DESC";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Task> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;

        } catch (SQLException e) {
            throw new RuntimeException("タスク取得に失敗: " + e.getMessage(), e);
        }
    }

    public Task create(Task t) {
        String sql = "INSERT INTO tasks(title, description, status, priority, due_date, created_date) VALUES(?,?,?,?,?,?)";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            LocalDateTime created = t.getCreatedDate() == null ? LocalDateTime.now() : t.getCreatedDate();
            ps.setString(1, notNull(t.getTitle()));
            ps.setString(2, t.getDescription());
            ps.setString(3, (t.getStatus() == null ? Status.TODO : t.getStatus()).toDb());
            ps.setString(4, (t.getPriority() == null ? Priority.MEDIUM : t.getPriority()).toDb());
            ps.setString(5, t.getDueDate() == null ? null : t.getDueDate().format(D));
            ps.setString(6, created.format(DT));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    t.setId(keys.getLong(1));
                }
            }
            t.setCreatedDate(created);
            return t;

        } catch (SQLException e) {
            throw new RuntimeException("タスク作成に失敗: " + e.getMessage(), e);
        }
    }

    public void update(Task t) {
        String sql = "UPDATE tasks SET title=?, description=?, status=?, priority=?, due_date=? WHERE id=?";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, notNull(t.getTitle()));
            ps.setString(2, t.getDescription());
            ps.setString(3, (t.getStatus() == null ? Status.TODO : t.getStatus()).toDb());
            ps.setString(4, (t.getPriority() == null ? Priority.MEDIUM : t.getPriority()).toDb());
            ps.setString(5, t.getDueDate() == null ? null : t.getDueDate().format(D));
            ps.setLong(6, t.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("タスク更新に失敗: " + e.getMessage(), e);
        }
    }

    public void delete(long id) {
        String sql = "DELETE FROM tasks WHERE id=?";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("タスク削除に失敗: " + e.getMessage(), e);
        }
    }

    private Task map(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        Status status = Status.fromDb(rs.getString("status"));
        Priority priority = Priority.fromDb(rs.getString("priority"));

        String due = rs.getString("due_date");
        LocalDate dueDate = (due == null || due.isBlank()) ? null : LocalDate.parse(due, D);

        String created = rs.getString("created_date");
        LocalDateTime createdDate = (created == null || created.isBlank()) ? LocalDateTime.now() : LocalDateTime.parse(created, DT);

        return new Task(id, title, description, status, priority, dueDate, createdDate);
    }

    private String notNull(String s) {
        return s == null ? "" : s;
    }
}
