package com.campus.lostfound.model;

/**
 * Represents an Administrator who verifies items, approves/rejects claims, and manages users.
 */
public class Admin extends User {

    public Admin() {
        super();
    }

    public Admin(int userId, String fullName, String username, String email,
                 String password, String department, String phone) {
        super(userId, fullName, username, email, password, department, phone);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Control Panel - Smart Campus Lost & Found";
    }
}
