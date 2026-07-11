package com.hirehub.application;

import com.hirehub.auth.User;
import com.hirehub.job.Job;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * One candidate's application to one job.
 *
 * The uniqueConstraint on (job_id, candidate_id) is enforced by the DATABASE itself, so a
 * candidate can never apply to the same job twice — even under a race condition. (We also
 * check in the service for a friendly error message; the constraint is the last line of defense.)
 */
@Entity
@Table(name = "applications",
       uniqueConstraints = @UniqueConstraint(
               name = "uq_application_job_candidate",
               columnNames = {"job_id", "candidate_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private User candidate;

    @Column(length = 3000)
    private String coverLetter;

    /** Populated when a candidate uploads a resume (stored in AWS S3 in prod). */
    private String resumeUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @Column(updatable = false)
    private Instant appliedAt;

    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        this.appliedAt = Instant.now();
        this.updatedAt = this.appliedAt;
        if (this.status == null) {
            this.status = ApplicationStatus.APPLIED;
        }
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
