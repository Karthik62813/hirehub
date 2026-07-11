package com.hirehub.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Incoming JSON for POST /api/applications. */
public record ApplyRequest(
        @NotNull Long jobId,
        @Size(max = 3000) String coverLetter
) {}
