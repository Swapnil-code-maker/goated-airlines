package com.goatedairlines.v2.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Login payload for {@code POST /api/auth/login}. No format validation
 * beyond "present" - format rules apply at registration time, not at login,
 * so pre-existing accounts are never locked out by a later tightening of
 * the format rules.
 */
public record LoginRequest(

        @NotBlank(message = "Email is required")
        String email,

        @NotBlank(message = "Password is required")
        String password

) {
}
