package com.goatedairlines.v2.dto.response;

import com.goatedairlines.v2.enums.UserRole;

/**
 * Response for {@code POST /api/auth/register} and {@code POST /api/auth/login}.
 */
public record AuthResponse(

        String token,
        String tokenType,
        Long userId,
        String fullName,
        String email,
        UserRole role

) {
    public static AuthResponse of(String token, Long userId, String fullName, String email, UserRole role) {
        return new AuthResponse(token, "Bearer", userId, fullName, email, role);
    }
}
