package com.hirehub.job;

import com.hirehub.auth.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * A job posting created by a recruiter.
 *
 * Relationship: MANY jobs belong to ONE recruiter (a User).
 *  - fetch = LAZY  -> the recruiter row is loaded only when we actually touch it
 *                     (good default; avoids loading data we don't need).
 *  - @JoinColumn   -> this creates a "recruiter_id" foreign-key column on the jobs table.
 */
@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 5000)
    private String description;

    private String location;

    /** Comma-separated skills, e.g. "Java,Spring Boot,AWS". A larger app would normalize these. */
    private String skills;

    /** FULL_TIME, PART_TIME, CONTRACT, HOURLY (kept as a String for simplicity). */
    private String employmentType;

    private Double minSalary;
    private Double maxSalary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recruiter_id", nullable = false)
    private User recruiter;

    @Column(updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
        if (this.status == null) {
            this.status = JobStatus.OPEN;
        }
    }
}
