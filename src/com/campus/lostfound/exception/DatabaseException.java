package com.campus.lostfound.exception;

/**
 * Wraps SQL and JDBC connectivity errors into a clean application exception.
 */
public class DatabaseException extends Exception {
    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
