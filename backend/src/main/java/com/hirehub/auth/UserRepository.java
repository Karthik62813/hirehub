package com.hirehub.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository.
 *
 * We only declare an interface — Spring generates the implementation at runtime.
 * JpaRepository already gives us save(), findById(), findAll(), deleteById(), etc.
 *
 * The two methods below are "derived queries": Spring parses the METHOD NAME
 * ("findByEmail", "existsByEmail") and writes the SQL for us.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
