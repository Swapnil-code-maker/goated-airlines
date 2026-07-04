package com.goatedairlines.v2.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Uniform error payload returned by {@code GlobalExceptionHandler} for
 * every non-2xx response. v1.0 had no equivalent (a console app just
 * printed {@code exception.getMessage()}); this is new for v2.0 since a
 * REST API needs a stable, parseable error contract.
 */
public record ApiErrorResponse(

        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<Map<String, String>> validationErrors

) {
    public static ApiErrorResponse of(int status, String error, String message, String path) {
        return new ApiErrorResponse(LocalDateTime.now(), status, error, message, path, null);
    }

    public static ApiErrorResponse ofValidation(int status, String error, String message, String path,
                                                 List<Map<String, String>> validationErrors) {
        return new ApiErrorResponse(LocalDateTime.now(), status, error, message, path, validationErrors);
    }
}
