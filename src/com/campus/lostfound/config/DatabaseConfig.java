package com.campus.lostfound.config;

/**
 * Stores JDBC connection configuration for MySQL.
 * Update DB_USER and DB_PASSWORD if your MySQL setup differs from XAMPP defaults.
 */
public final class DatabaseConfig {
    public static final String DB_URL =
            "jdbc:mysql://localhost:3306/smart_campus_lost_found?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "";
    public static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    private DatabaseConfig() {
        // Prevent instantiation
    }
}
