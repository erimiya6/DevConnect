package com.devconnect.DevConnect.exception;

/**
 * Thrown when a requested developer, project or skill does not exist.
 * The global exception handler turns this into HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
