package com.messagingsystem.exception;

// Thrown when a referenced id does not exist or the caller is not allowed to see it
// (we map this to HTTP 404 in {@link GlobalExceptionHandler}).
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
