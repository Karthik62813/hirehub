package com.hirehub.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pure UNIT test (no Spring context) for the JWT logic. Fast and focused.
 * We use ReflectionTestUtils to inject the @Value fields that Spring would normally set.
 */
class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                "unit-test-secret-key-that-is-definitely-long-enough-256-bits-0123456789");
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3_600_000L); // 1 hour
    }

    private UserDetails user(String email) {
        return User.withUsername(email).password("x").authorities("ROLE_CANDIDATE").build();
    }

    @Test
    void generatesTokenWhoseSubjectIsTheEmail() {
        String token = jwtService.generateToken(user("alice@hirehub.com"));
        assertThat(jwtService.extractUsername(token)).isEqualTo("alice@hirehub.com");
    }

    @Test
    void validatesAGoodTokenForTheSameUser() {
        UserDetails u = user("bob@hirehub.com");
        String token = jwtService.generateToken(u);
        assertThat(jwtService.isTokenValid(token, u)).isTrue();
    }

    @Test
    void rejectsTokenForADifferentUser() {
        String token = jwtService.generateToken(user("bob@hirehub.com"));
        assertThat(jwtService.isTokenValid(token, user("mallory@hirehub.com"))).isFalse();
    }
}
