package com.campus.lostfound.dao.impl;

import com.campus.lostfound.dao.UserDAO;
import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.Admin;
import com.campus.lostfound.model.Student;
import com.campus.lostfound.model.User;
import com.campus.lostfound.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class UserDAOImpl implements UserDAO {

    @Override
    public User authenticate(String username, String password) throws DatabaseException {
        String sql = "SELECT user_id, full_name, username, email, password, role, department, phone "
                + "FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error authenticating user: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public boolean registerUser(User user) throws DatabaseException {
        String sql = "INSERT INTO users (full_name, username, email, password, role, department, phone) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole());
            ps.setString(6, user.getDepartment());
            ps.setString(7, user.getPhone());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error registering user: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean usernameOrEmailExists(String username, String email) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? OR email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking user existence: " + e.getMessage(), e);
        }
        return false;
    }

    @Override
    public ArrayList<User> getAllUsers() throws DatabaseException {
        ArrayList<User> users = new ArrayList<>();
        String sql = "SELECT user_id, full_name, username, email, password, role, department, phone "
                + "FROM users ORDER BY user_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching users: " + e.getMessage(), e);
        }
        return users;
    }

    @Override
    public boolean deleteUser(int userId) throws DatabaseException {
        String sql = "DELETE FROM users WHERE user_id = ? AND role <> 'ADMIN'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting user: " + e.getMessage(), e);
        }
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        int userId = rs.getInt("user_id");
        String fullName = rs.getString("full_name");
        String username = rs.getString("username");
        String email = rs.getString("email");
        String password = rs.getString("password");
        String department = rs.getString("department");
        String phone = rs.getString("phone");

        if ("ADMIN".equalsIgnoreCase(role)) {
            return new Admin(userId, fullName, username, email, password, department, phone);
        }
        return new Student(userId, fullName, username, email, password, department, phone);
    }
}
