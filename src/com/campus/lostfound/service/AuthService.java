package com.campus.lostfound.service;

import com.campus.lostfound.dao.UserDAO;
import com.campus.lostfound.dao.impl.UserDAOImpl;
import com.campus.lostfound.exception.AuthenticationException;
import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.exception.ValidationException;
import com.campus.lostfound.model.Student;
import com.campus.lostfound.model.User;

import java.util.ArrayList;

/**
 * Handles user login, student registration, and user management.
 */
public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAOImpl();
    }

    public User login(String username, String password)
            throws ValidationException, AuthenticationException, DatabaseException {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            throw new ValidationException("Username and password are required.");
        }
        User user = userDAO.authenticate(username.trim(), password);
        if (user == null) {
            throw new AuthenticationException("Invalid username or password.");
        }
        return user;
    }

    public void registerStudent(String fullName, String username, String email,
                                String password, String department, String phone)
            throws ValidationException, AuthenticationException, DatabaseException {
        if (isBlank(fullName) || isBlank(username) || isBlank(email) || isBlank(password)) {
            throw new ValidationException("Full Name, Username, Email, and Password are required.");
        }
        if (!email.contains("@") || !email.contains(".")) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (password.length() < 4) {
            throw new ValidationException("Password must be at least 4 characters long.");
        }
        if (userDAO.usernameOrEmailExists(username.trim(), email.trim())) {
            throw new AuthenticationException("Username or email is already registered.");
        }

        Student student = new Student(
                0,
                fullName.trim(),
                username.trim(),
                email.trim(),
                password,
                isBlank(department) ? "General" : department.trim(),
                phone == null ? "" : phone.trim()
        );
        if (!userDAO.registerUser(student)) {
            throw new DatabaseException("Failed to register student account.");
        }
    }

    public ArrayList<User> getAllUsers() throws DatabaseException {
        return userDAO.getAllUsers();
    }

    public boolean deleteUser(int userId) throws DatabaseException {
        return userDAO.deleteUser(userId);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
