package com.example.todoapp.dao;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Db {
    private static final String JDBC_PREFIX = "jdbc:sqlite:";
    private static final Path DB_PATH = Path.of("todo.db");

    private Db() {}

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(JDBC_PREFIX + DB_PATH.toAbsolutePath());
    }

    public static void init() {
        String sql =
                "CREATE TABLE IF NOT EXISTS tasks (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  title TEXT NOT NULL," +
                "  description TEXT," +
                "  status TEXT NOT NULL," +
                "  priority TEXT NOT NULL," +
                "  due_date TEXT," +
                "  created_date TEXT NOT NULL" +
                ");";
        try (Connection con = connect();
             Statement st = con.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("DB初期化に失敗しました: " + e.getMessage(), e);
        }
    }
}
