package com.goatedairlines.v2.repository;

import com.goatedairlines.v2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA replacement for v1.0's {@code UserRepository} /
 * {@code UserRepositoryImpl}. {@code findByEmail} backs both registration's
 * uniqueness check and the JWT {@code UserDetailsService} lookup at login.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

}
