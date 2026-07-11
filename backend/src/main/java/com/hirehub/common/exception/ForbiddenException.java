package com.hirehub.common.exception;

/**
 * Thrown when a user is authenticated but not allowed to touch this specific resource
 * (e.g. a recruiter editing someone else's job posting).
 * Mapped to HTTP 403 by GlobalExceptionHandler.
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
