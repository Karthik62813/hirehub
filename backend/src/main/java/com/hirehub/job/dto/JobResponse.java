package com.hirehub.job.dto;

import com.hirehub.job.Job;
import com.hirehub.job.JobStatus;

import java.time.Instant;

/** Outgoing JSON for a job. Note we expose the recruiter's NAME, never the whole User entity. */
public record JobResponse(
        Long id,
        String title,
        String description,
        String location,
        String skills,
        String employmentType,
        Double minSalary,
        Double maxSalary,
        JobStatus status,
        String recruiterName,
        Long recruiterId,
        Instant createdAt
) {
    /** Map an entity -> DTO. Keeping this here keeps controllers/services clean. */
    public static JobResponse from(Job job) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getLocation(),
                job.getSkills(),
                job.getEmploymentType(),
                job.getMinSalary(),
                job.getMaxSalary(),
                job.getStatus(),
                job.getRecruiter().getFullName(),
                job.getRecruiter().getId(),
                job.getCreatedAt()
        );
    }
}
