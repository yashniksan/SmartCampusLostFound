package com.campus.lostfound.exception;

/**
 * Thrown when login or registration authentication fails.
 */
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}
