package com.campus.lostfound.model;

/**
 * Abstract base class representing a campus user.
 * Demonstrates Abstraction, Encapsulation, Constructors, and Polymorphism.
 */
public abstract class User {
    private int userId;
    private String fullName;
    private String username;
    private String email;
    private String password;
    private String department;
    private String phone;

    public User() {
    }

    public User(int userId, String fullName, String username, String email,
                String password, String department, String phone) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.password = password;
        this.department = department;
        this.phone = phone;
    }

    // Abstract methods overridden by Student and Admin (Polymorphism)
    public abstract String getRole();

    public abstract String getDashboardTitle();

    public String getWelcomeBanner() {
        return "Welcome, " + fullName + " (" + getRole() + ")";
    }

    // Encapsulated Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
