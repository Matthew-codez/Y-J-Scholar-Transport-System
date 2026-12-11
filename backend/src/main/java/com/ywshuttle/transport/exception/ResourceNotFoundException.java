package com.ywshuttle.transport.exception;

/** Thrown when a record requested by id does not exist. Mapped to HTTP 404 by GlobalExceptionHandler. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
