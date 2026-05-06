package com.autodoc.exception;

/**
 * Exception thrown when a conflict is detected, such as optimistic lock failure
 * or concurrent edit conflict (ETag mismatch).
 * 
 * HTTP Status: 409 Conflict
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }

    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
