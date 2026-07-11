package com.hirehub.application.dto;

import com.hirehub.application.Application;
import com.hirehub.application.ApplicationStatus;

import java.time.Instant;

/** Outgoing JSON for an application (flattened view of candidate + job + status). */
public record ApplicationResponse(
        Long id,
        Long jobId,
        String jobTitle,
        Long candidateId,
        String candidateName,
        String candidateEmail,
        String coverLetter,
        String resumeUrl,
        ApplicationStatus status,
        Instant appliedAt,
        Instant updatedAt
) {
    public static ApplicationResponse from(Application a) {
        return new ApplicationResponse(
                a.getId(),
                a.getJob().getId(),
                a.getJob().getTitle(),
                a.getCandidate().getId(),
                a.getCandidate().getFullName(),
                a.getCandidate().getEmail(),
                a.getCoverLetter(),
                a.getResumeUrl(),
                a.getStatus(),
                a.getAppliedAt(),
                a.getUpdatedAt()
        );
    }
}
