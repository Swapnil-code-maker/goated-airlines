package com.goatedairlines.v2.exception;

/**
 * Thrown when the request conflicts with the current state of the resource
 * (email already registered, seat no longer AVAILABLE, booking already
 * paid, etc.). Maps to HTTP 409.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }

}
