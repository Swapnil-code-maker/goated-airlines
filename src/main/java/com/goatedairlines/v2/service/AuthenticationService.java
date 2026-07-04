package com.goatedairlines.v2.service;

import com.goatedairlines.v2.dto.request.LoginRequest;
import com.goatedairlines.v2.dto.request.RegisterRequest;
import com.goatedairlines.v2.dto.response.AuthResponse;

/**
 * Port of v1.0's {@code AuthenticationService}: register + login. v2.0
 * additionally issues a JWT on success, replacing v1.0's in-memory
 * "logged-in user" console session.
 */
public interface AuthenticationService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

}
