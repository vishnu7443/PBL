package com.college.exception;

/**
 * Thrown when a database operation fails.
 * Wraps SQLExceptions and hides raw SQL details from the UI.
 */
public class DatabaseException extends Exception {

    private final int errorCode;

    public DatabaseException(String message) {
        super(message);
        this.errorCode = -1;
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = -1;
    }

    public DatabaseException(String message, int errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public int getErrorCode() {
        return errorCode;
    }
}
