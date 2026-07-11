package com.hirehub.auth.dto;

import com.hirehub.auth.Role;

/** Returned by register/login. The client stores 'token' and sends it as a Bearer header. */
public record AuthResponse(
        String token,
        String tokenType,   // always "Bearer"
        String email,
        String fullName,
        Role role
) {}
