package com.devconnect.DevConnect.exception;

/**
 * Thrown when a unique field (email, phone number, GitHub/LinkedIn handle,
 * skill name) is already used. The global exception handler turns this into
 * HTTP 409 Conflict.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
