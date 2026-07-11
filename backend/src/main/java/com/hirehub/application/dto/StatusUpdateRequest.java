package com.hirehub.application.dto;

import com.hirehub.application.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

/** Incoming JSON for PATCH /api/applications/{id}/status. */
public record StatusUpdateRequest(
        @NotNull ApplicationStatus status
) {}
