package com.hirehub.application;

import com.hirehub.application.dto.ApplicationResponse;
import com.hirehub.application.dto.ApplyRequest;
import com.hirehub.auth.User;
import com.hirehub.auth.UserRepository;
import com.hirehub.common.exception.BadRequestException;
import com.hirehub.common.exception.ForbiddenException;
import com.hirehub.common.exception.ResourceNotFoundException;
import com.hirehub.job.Job;
import com.hirehub.job.JobRepository;
import com.hirehub.job.JobStatus;
import com.hirehub.notification.NotificationMessage;
import com.hirehub.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The Applicant Tracking System core: apply to jobs, list applications, and move
 * candidates through the hiring pipeline.
 *
 * (In Day 2 we publish a realtime WebSocket event from apply() and updateStatus()
 *  so candidates/recruiters get live updates — the hook points are marked below.)
 */
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public ApplicationResponse apply(String candidateEmail, ApplyRequest req) {
        User candidate = getUser(candidateEmail);
        Job job = jobRepository.findById(req.jobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + req.jobId()));

        if (job.getStatus() == JobStatus.CLOSED) {
            throw new BadRequestException("This job is closed for applications");
        }
        if (applicationRepository.existsByJobIdAndCandidateId(job.getId(), candidate.getId())) {
            throw new BadRequestException("You have already applied to this job");
        }

        Application app = Application.builder()
                .job(job)
                .candidate(candidate)
                .coverLetter(req.coverLetter())
                .status(ApplicationStatus.APPLIED)
                .build();
        applicationRepository.save(app);

        // Realtime: push a live notification to the recruiter that a new applicant arrived.
        notificationService.notifyUser(
                job.getRecruiter().getEmail(),
                NotificationMessage.of("NEW_APPLICANT",
                        candidate.getFullName() + " applied to \"" + job.getTitle() + "\"",
                        app.getId()));

        return ApplicationResponse.from(app);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> myApplications(String candidateEmail, Pageable pageable) {
        User candidate = getUser(candidateEmail);
        return applicationRepository.findByCandidateId(candidate.getId(), pageable)
                .map(ApplicationResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> applicantsForJob(String recruiterEmail, Long jobId, Pageable pageable) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));
        if (!job.getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ForbiddenException("You can only view applicants for your own jobs");
        }
        return applicationRepository.findByJobId(jobId, pageable).map(ApplicationResponse::from);
    }

    @Transactional
    public ApplicationResponse updateStatus(String recruiterEmail, Long applicationId, ApplicationStatus newStatus) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));

        // Only the recruiter who owns the underlying job may change an applicant's status.
        if (!app.getJob().getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ForbiddenException("You can only update applicants for your own jobs");
        }

        app.setStatus(newStatus);   // dirty checking updates the row on commit

        // Realtime: push a live notification to the candidate that their status changed.
        notificationService.notifyUser(
                app.getCandidate().getEmail(),
                NotificationMessage.of("STATUS_CHANGE",
                        "Your application for \"" + app.getJob().getTitle() + "\" is now " + newStatus,
                        app.getId()));

        return ApplicationResponse.from(app);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
