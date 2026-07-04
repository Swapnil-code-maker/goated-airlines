package com.goatedairlines.v2.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Registration payload for {@code POST /api/auth/register}.
 *
 * <p><b>Improvement over v1.0:</b> v1.0's {@code AuthenticationServiceImpl.register}
 * only checked that fields were non-blank - no email format check, no
 * password strength minimum, no phone number format check. v2.0 adds format
 * validation via Bean Validation (explicitly required by the v2.0 spec)
 * since a REST API accepts untrusted network input directly, unlike a
 * console app where the developer was typing at their own keyboard. The
 * underlying business rules (email must be unique, password is BCrypt
 * hashed, new accounts default to role USER) are unchanged.</p>
 */
public record RegisterRequest(

        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
        String password,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number must be 10 to 15 digits")
        String phoneNumber

) {
}
