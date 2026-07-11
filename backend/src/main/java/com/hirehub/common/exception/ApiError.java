package com.hirehub.common.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

/**
 * A single, consistent JSON shape for every error the API returns.
 * A Java 'record' is an immutable data carrier — perfect for DTOs.
 *
 * @JsonInclude(NON_NULL) hides fieldErrors from the JSON when it's null
 * (so simple errors stay clean).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {}
