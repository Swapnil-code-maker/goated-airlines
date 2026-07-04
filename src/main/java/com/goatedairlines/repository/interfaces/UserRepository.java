package com.goatedairlines.repository.interfaces;

import com.goatedairlines.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(Integer userId);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    User update(User user);

    boolean delete(Integer userId);
}