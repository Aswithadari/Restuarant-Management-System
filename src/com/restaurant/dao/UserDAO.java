package com.restaurant.dao;

import com.restaurant.model.User;
import com.restaurant.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User validateUser(String username, String password) throws SQLException {
        // TODO: Replace plain-text passwords with hashed passwords (e.g., BCrypt).
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    com.restaurant.util.LoggerHelper.logInfo("User logged in: " + username);
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            com.restaurant.model.UserRole.valueOf(rs.getString("role")));
                } else {
                    com.restaurant.util.LoggerHelper.logWarning("Failed login attempt for user: " + username);
                }
            }
        }
        return null;
    }
}
