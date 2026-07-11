package com.hirehub.auth.dto;

import com.hirehub.auth.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Incoming JSON for POST /api/auth/register.
 *
 * The jakarta.validation annotations are checked automatically when the controller
 * method uses @Valid. If any fail, Spring throws MethodArgumentNotValidException,
 * which our GlobalExceptionHandler turns into a 400 with a per-field error map.
 *
 * We use a DTO (not the User entity) so the client can NEVER set fields like id,
 * createdAt, or a pre-hashed password. DTO-vs-entity separation is a common interview point.
 */
public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotBlank String fullName,
        @NotNull Role role    // CANDIDATE or RECRUITER (ADMIN is rejected in the service)
) {}
