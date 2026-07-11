package com.hirehub.auth;

import com.hirehub.auth.dto.AuthResponse;
import com.hirehub.auth.dto.LoginRequest;
import com.hirehub.auth.dto.RegisterRequest;
import com.hirehub.common.exception.BadRequestException;
import com.hirehub.security.CustomUserDetailsService;
import com.hirehub.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for registration and login.
 * Controllers stay thin; the real work lives in @Service classes like this one.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (req.role() == Role.ADMIN) {
            throw new BadRequestException("You cannot register as ADMIN");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new BadRequestException("Email already registered: " + req.email());
        }

        User user = User.builder()
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))   // hash before storing
                .fullName(req.fullName())
                .role(req.role())
                .build();
        userRepository.save(user);

        return buildResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        // Delegates to DaoAuthenticationProvider: loads the user, BCrypt-checks the password.
        // Throws BadCredentialsException (-> 401) if it doesn't match.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));

        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        UserDetails details = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(details);
        return new AuthResponse(token, "Bearer", user.getEmail(), user.getFullName(), user.getRole());
    }
}
