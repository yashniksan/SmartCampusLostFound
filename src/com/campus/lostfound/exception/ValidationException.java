package com.campus.lostfound.exception;

/**
 * Thrown when user input fails business or form validation.
 */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
