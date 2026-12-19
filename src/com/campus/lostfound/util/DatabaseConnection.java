package com.campus.lostfound.util;

import com.campus.lostfound.config.DatabaseConfig;
import com.campus.lostfound.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages JDBC connections to the MySQL database.
 */
public final class DatabaseConnection {

    static {
        try {
            Class.forName(DatabaseConfig.DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Add mysql-connector-j JAR to lib/ folder.");
        }
    }

    private DatabaseConnection() {
    }

    /**
     * Opens and returns a fresh JDBC Connection.
     */
    public static Connection getConnection() throws DatabaseException {
        try {
            return DriverManager.getConnection(
                    DatabaseConfig.DB_URL,
                    DatabaseConfig.DB_USER,
                    DatabaseConfig.DB_PASSWORD
            );
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to connect to MySQL database. Ensure XAMPP MySQL is running and schema.sql is imported.\nDetails: "
                            + e.getMessage(), e);
        }
    }
}
