package com.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqliteTaskRepository implements TaskRepository {

    public SqliteTaskRepository() {
        try (Connection con = Database.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tasks (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  title TEXT NOT NULL,
                  memo TEXT NOT NULL DEFAULT '',
                  status TEXT NOT NULL DEFAULT 'TODO',
                  created_at TEXT NOT NULL DEFAULT (datetime('now')),
                  updated_at TEXT NOT NULL DEFAULT (datetime('now'))
                )
            """);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void insert(Task task) {
        String sql = """
            INSERT INTO tasks(title, memo, status, created_at, updated_at)
            VALUES (?, ?, ?, datetime('now'), datetime('now'))
        """;

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, task.getTitle());
            ps.setString(2, task.getMemo() == null ? "" : task.getMemo());
            ps.setString(3, task.getStatus() == null ? "TODO" : task.getStatus());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Task> findAll() {
        String sql = """
            SELECT id, title, memo, status, created_at, updated_at
            FROM tasks
            ORDER BY id DESC
        """;

        List<Task> list = new ArrayList<>();

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Task t = new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("memo"),
                        rs.getString("status"),
                        rs.getString("created_at"),
                        rs.getString("updated_at")
                );
                list.add(t);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return list;
    }

    // ★更新（Update）
    @Override
    public void update(Task task) {
        String sql = """
            UPDATE tasks
            SET title = ?, memo = ?, updated_at = datetime('now')
            WHERE id = ?
        """;

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, task.getTitle());
            ps.setString(2, task.getMemo() == null ? "" : task.getMemo());
            ps.setInt(3, task.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // ★削除（Delete）
    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
