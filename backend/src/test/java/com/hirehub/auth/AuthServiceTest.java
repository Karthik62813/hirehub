package com.hirehub.auth;

import com.hirehub.auth.dto.RegisterRequest;
import com.hirehub.common.exception.BadRequestException;
import com.hirehub.security.CustomUserDetailsService;
import com.hirehub.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * UNIT test for AuthService using Mockito to mock every collaborator.
 * Demonstrates the classic mock/when/assert pattern interviewers ask about.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock AuthenticationManager authenticationManager;
    @Mock CustomUserDetailsService userDetailsService;

    @InjectMocks AuthService authService;

    @Test
    void register_rejectsSelfAssignedAdminRole() {
        RegisterRequest req = new RegisterRequest("hacker@hirehub.com", "secret123", "H", Role.ADMIN);
        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("ADMIN");
    }

    @Test
    void register_rejectsDuplicateEmail() {
        when(userRepository.existsByEmail("taken@hirehub.com")).thenReturn(true);
        RegisterRequest req = new RegisterRequest("taken@hirehub.com", "secret123", "T", Role.CANDIDATE);
        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already registered");
    }
}
