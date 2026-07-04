package com.goatedairlines.v2.dto.response;

import com.goatedairlines.v2.enums.UserRole;
import com.goatedairlines.v2.enums.UserStatus;

import java.time.LocalDateTime;

/**
 * Response for {@code GET /api/users/profile}. Never includes the password
 * hash - v1.0's console never printed it either, and a REST API must not
 * expose entities directly regardless.
 */
public record UserProfileResponse(

        Long userId,
        String fullName,
        String email,
        String phoneNumber,
        UserRole role,
        UserStatus status,
        LocalDateTime createdAt

) {
}
