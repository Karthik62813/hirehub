package com.hirehub.auth;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * A registered user (candidate, recruiter, or admin).
 *
 * JPA notes:
 *  - @Entity  -> Hibernate maps this class to a DB table.
 *  - @Table(name="users") -> "user" is a reserved word in many databases, so we name it "users".
 *  - Lombok @Getter/@Setter/@Builder generate boilerplate at compile time.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // DB auto-increments the primary key
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    /** BCrypt-hashed password. We NEVER store or return the plain-text password. */
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)   // store "CANDIDATE"/"RECRUITER"/"ADMIN" as text, not 0/1/2
    @Column(nullable = false)
    private Role role;

    @Column(updatable = false)
    private Instant createdAt;

    /** JPA lifecycle callback: set the creation timestamp just before the first INSERT. */
    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
