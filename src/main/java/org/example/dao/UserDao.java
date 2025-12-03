package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.example.Db;

public class UserDao {

    // plaintext password for demo
    public long createUser(String displayName, String password, boolean isAdmin) throws SQLException {
        final String sql = "INSERT INTO `User` (display_name, `password`, is_admin) VALUES (?, ?, ?)"; // identifier
                                                                                                       // quotes for
                                                                                                       // user
        try (Connection c = Db.get();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, displayName);
            ps.setString(2, password);
            ps.setBoolean(3, isAdmin);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    return rs.getLong(1);
            }
        }
        throw new SQLException("Failed to create user (no generated key).");
    }

    // Login with exact match on display_name + password (plaintext)
    // returns -1 if not found, user_id otherwise
    public long login(String displayName, String password) throws SQLException {
        final String sql = "SELECT user_id FROM `User` WHERE display_name = ? AND `password` = ?";
        try (Connection c = Db.get();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, displayName);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                } else {
                    return -1;
                }
            }
        }
    }
}
