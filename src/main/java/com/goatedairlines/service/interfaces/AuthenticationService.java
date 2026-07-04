package com.goatedairlines.service.interfaces;

import com.goatedairlines.model.User;

public interface AuthenticationService {

    User register(User user);

    User login(String email, String password);

    boolean emailExists(String email);

}