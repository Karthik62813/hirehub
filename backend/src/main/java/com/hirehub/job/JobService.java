package com.hirehub.job;

import com.hirehub.auth.User;
import com.hirehub.auth.UserRepository;
import com.hirehub.common.exception.ForbiddenException;
import com.hirehub.common.exception.ResourceNotFoundException;
import com.hirehub.job.dto.JobRequest;
import com.hirehub.job.dto.JobResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for jobs.
 *
 * @Transactional(readOnly = true) on reads keeps the Hibernate session open while we map
 * entity -> DTO, so touching the LAZY 'recruiter' is safe (no LazyInitializationException).
 * On writes, @Transactional gives us atomic commit/rollback and Hibernate "dirty checking"
 * (changing a managed entity's fields auto-updates the row on commit — no explicit save needed).
 */
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<JobResponse> search(String q, Pageable pageable) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return jobRepository.search(query, pageable).map(JobResponse::from);
    }

    @Transactional(readOnly = true)
    public JobResponse getById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + id));
        return JobResponse.from(job);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getMyJobs(String recruiterEmail, Pageable pageable) {
        User recruiter = getUser(recruiterEmail);
        return jobRepository.findByRecruiterId(recruiter.getId(), pageable).map(JobResponse::from);
    }

    @Transactional
    public JobResponse create(String recruiterEmail, JobRequest req) {
        User recruiter = getUser(recruiterEmail);
        Job job = Job.builder()
                .title(req.title())
                .description(req.description())
                .location(req.location())
                .skills(req.skills())
                .employmentType(req.employmentType())
                .minSalary(req.minSalary())
                .maxSalary(req.maxSalary())
                .status(JobStatus.OPEN)
                .recruiter(recruiter)
                .build();
        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public JobResponse update(String recruiterEmail, Long id, JobRequest req) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + id));
        ensureOwner(job, recruiterEmail);
        job.setTitle(req.title());
        job.setDescription(req.description());
        job.setLocation(req.location());
        job.setSkills(req.skills());
        job.setEmploymentType(req.employmentType());
        job.setMinSalary(req.minSalary());
        job.setMaxSalary(req.maxSalary());
        return JobResponse.from(job); // dirty checking flushes changes on commit
    }

    @Transactional
    public void close(String recruiterEmail, Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + id));
        ensureOwner(job, recruiterEmail);
        job.setStatus(JobStatus.CLOSED);
    }

    // ---- helpers ----

    private void ensureOwner(Job job, String recruiterEmail) {
        if (!job.getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ForbiddenException("You can only modify your own job postings");
        }
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
