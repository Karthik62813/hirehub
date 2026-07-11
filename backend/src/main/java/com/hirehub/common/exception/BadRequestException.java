package com.hirehub.common.exception;

/**
 * Thrown for invalid business input (e.g. duplicate email, applying twice).
 * Mapped to HTTP 400 by GlobalExceptionHandler.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
