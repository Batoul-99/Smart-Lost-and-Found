package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {
    private static final String url = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/lostfound");
    private static final String user = System.getenv().getOrDefault("DB_USER", "root");
    private static final String password = System.getenv().getOrDefault("DB_PASSWORD", "");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
