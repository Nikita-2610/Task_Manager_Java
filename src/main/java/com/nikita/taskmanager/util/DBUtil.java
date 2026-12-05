package com.nikita.taskmanager.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    private static final String URL = System.getenv().getOrDefault(
        "TASK_DB_URL", "jdbc:mysql://localhost:3306/task_manager?useSSL=false&serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("TASK_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("TASK_DB_PASSWORD", "Nikita@26");

    private DBUtil() {}
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL JDBC Driver Loaded Successfully!");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}