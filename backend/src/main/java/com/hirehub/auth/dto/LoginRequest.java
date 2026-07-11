package com.hirehub.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Incoming JSON for POST /api/auth/login. */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {}
