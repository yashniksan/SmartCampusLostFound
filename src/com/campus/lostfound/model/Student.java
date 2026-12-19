package com.campus.lostfound.model;

/**
 * Represents a Student user who can report lost/found items, search, and submit claims.
 */
public class Student extends User {

    public Student() {
        super();
    }

    public Student(int userId, String fullName, String username, String email,
                   String password, String department, String phone) {
        super(userId, fullName, username, email, password, department, phone);
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    @Override
    public String getDashboardTitle() {
        return "Student Portal - Smart Campus Lost & Found";
    }
}
