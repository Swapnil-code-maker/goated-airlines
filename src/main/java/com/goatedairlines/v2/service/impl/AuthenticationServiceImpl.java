package com.goatedairlines.v2.service.impl;

import com.goatedairlines.v2.dto.request.LoginRequest;
import com.goatedairlines.v2.dto.request.RegisterRequest;
import com.goatedairlines.v2.dto.response.AuthResponse;
import com.goatedairlines.v2.entity.User;
import com.goatedairlines.v2.enums.UserRole;
import com.goatedairlines.v2.enums.UserStatus;
import com.goatedairlines.v2.exception.ConflictException;
import com.goatedairlines.v2.repository.UserRepository;
import com.goatedairlines.v2.security.AppUserPrincipal;
import com.goatedairlines.v2.security.JwtService;
import com.goatedairlines.v2.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Port of v1.0's {@code AuthenticationServiceImpl}.
 *
 * <p>v1.0 only checked for null/blank fields here (see
 * {@code RegisterRequest}'s Javadoc for why v2.0 adds Bean Validation
 * format checks at the DTO boundary instead). The core business rules -
 * unique email, BCrypt-hashed password, new accounts default to role
 * {@code USER} and status {@code ACTIVE} - are unchanged.</p>
 *
 * <p>Login now goes through Spring Security's {@link AuthenticationManager}
 * (backed by {@code DaoAuthenticationProvider} + {@code CustomUserDetailsService})
 * instead of manually comparing a BCrypt hash. {@link org.springframework.security.authentication.BadCredentialsException}
 * is thrown generically for both "email not found" and "wrong password" -
 * the same "Invalid email or password" ambiguity v1.0 deliberately used to
 * avoid leaking which part was wrong.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email is already registered.");
        }

        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phoneNumber(request.phoneNumber())
                .role(UserRole.USER)
                .status(UserStatus.ACTIVE)
                .build();

        User saved = userRepository.save(user);
        log.info("Registered new user id={}", saved.getUserId());

        String token = jwtService.generateToken(new AppUserPrincipal(saved));
        return AuthResponse.of(token, saved.getUserId(), saved.getFullName(), saved.getEmail(), saved.getRole());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        AppUserPrincipal principal = (AppUserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();

        String token = jwtService.generateToken(principal);
        log.info("User id={} logged in", user.getUserId());

        return AuthResponse.of(token, user.getUserId(), user.getFullName(), user.getEmail(), user.getRole());
    }

}
