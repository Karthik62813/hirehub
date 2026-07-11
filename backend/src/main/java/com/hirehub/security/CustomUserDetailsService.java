package com.hirehub.security;

import com.hirehub.auth.User;
import com.hirehub.auth.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * The bridge between OUR User table and Spring Security.
 *
 * Spring Security doesn't know about our entity — it works with its own UserDetails type.
 * This class loads our User by email and adapts it into a Spring Security user
 * (username = email, password = the BCrypt hash, authorities = "ROLE_XXX").
 *
 * @RequiredArgsConstructor (Lombok) generates a constructor for all 'final' fields,
 * which is how we do constructor-based Dependency Injection.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("No user with email " + email));

        // Spring Security prefixes roles with "ROLE_" by convention.
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())))
                .build();
    }
}
