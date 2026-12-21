package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class UserDatabase {

    // returns the user if the username and password are correct, otherwise null
    public static User checkLogin(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String salt = rs.getString("password_salt");
                String savedHash = rs.getString("password_hash");
                if (PasswordHasher.check(password, salt, savedHash)) {
                    return readUser(rs);
                }
            }
        }
        return null;
    }

    public static boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE username = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    public static void insertUser(String username, String fullName, String email, Role role,
                                  String passwordHash, String salt) throws SQLException {
        String sql = "INSERT INTO users (username, full_name, email, role, password_hash, password_salt) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, fullName);
            ps.setString(3, email);
            ps.setString(4, role.name());
            ps.setString(5, passwordHash);
            ps.setString(6, salt);
            ps.executeUpdate();
        }
    }

    private static User readUser(ResultSet rs) throws SQLException {
        LocalDateTime createdAt = null;
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            createdAt = created.toLocalDateTime();
        }
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("email"),
                Role.valueOf(rs.getString("role")),
                rs.getBoolean("is_active"),
                createdAt
        );
    }
}