package com.goatedairlines.v2.exception;

/**
 * Thrown when a requested entity does not exist. Maps to HTTP 404.
 *
 * <p>v1.0 used a single {@code IllegalArgumentException} for both "not
 * found" and "invalid input" cases, which was fine for a console app that
 * just printed {@code exception.getMessage()}. A REST API needs the two
 * distinguished so clients get the correct status code (404 vs 400).</p>
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

}
