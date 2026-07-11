package com.hirehub.job.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Incoming JSON for creating/updating a job. */
public record JobRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 5000) String description,
        @NotBlank String location,
        String skills,
        String employmentType,
        @PositiveOrZero Double minSalary,
        @PositiveOrZero Double maxSalary
) {}
