package com.college.exception;

/**
 * Thrown when authentication fails (wrong credentials, inactive account, etc.).
 */
public class AuthenticationException extends Exception {

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
