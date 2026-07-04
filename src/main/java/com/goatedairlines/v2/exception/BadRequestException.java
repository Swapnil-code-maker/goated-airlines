package com.goatedairlines.v2.exception;

/**
 * Thrown when the request is well-formed but violates a business rule
 * (invalid state transition, invalid format that Bean Validation can't
 * express, etc.). Maps to HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

}
