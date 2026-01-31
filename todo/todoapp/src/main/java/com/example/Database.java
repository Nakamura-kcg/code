package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    // SQLite のファイル名（プロジェクト直下）
    private static final String URL = "jdbc:sqlite:todo.db";

    // 最初にこのクラスが使われたときにテーブルを用意
    static {
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {

            String sql = """
                    CREATE TABLE IF NOT EXISTS tasks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        title TEXT NOT NULL,
                        memo TEXT,
                        status TEXT NOT NULL DEFAULT 'TODO',
                        created_at TEXT NOT NULL,
                        updated_at TEXT NOT NULL
                    )
                    """;
            stmt.execute(sql);
            System.out.println("[DB] tasks テーブルを確認／作成しました");

        } catch (SQLException e) {
            System.err.println("[DB] 初期化に失敗しました");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}
