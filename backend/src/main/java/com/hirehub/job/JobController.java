package com.hirehub.job;

import com.hirehub.job.dto.JobRequest;
import com.hirehub.job.dto.JobResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Job endpoints.
 *
 * Public:      GET /api/jobs (search), GET /api/jobs/{id}
 * Recruiter:   POST /api/jobs, PUT /api/jobs/{id}, PATCH /api/jobs/{id}/close, GET /api/jobs/mine
 *
 * 'Authentication auth' is injected by Spring Security; auth.getName() is the logged-in user's email.
 * @PreAuthorize("hasRole('RECRUITER')") enforces the role at the method level (defense in depth).
 */
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Jobs", description = "Browse, search, and manage job postings")
public class JobController {

    private final JobService jobService;

    @GetMapping
    @Operation(summary = "Search & list OPEN jobs (public, paginated). Try ?q=java&page=0&size=10")
    public Page<JobResponse> search(
            @RequestParam(required = false) String q,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return jobService.search(q, pageable);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "List my own postings (recruiter only)")
    public Page<JobResponse> myJobs(
            Authentication auth,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return jobService.getMyJobs(auth.getName(), pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one job by id (public)")
    public JobResponse getOne(@PathVariable Long id) {
        return jobService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Post a new job (recruiter only)")
    public ResponseEntity<JobResponse> create(@Valid @RequestBody JobRequest request, Authentication auth) {
        JobResponse created = jobService.create(auth.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Update a job (owner recruiter only)")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request, Authentication auth) {
        return jobService.update(auth.getName(), id, request);
    }

    @PatchMapping("/{id}/close")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Close a job so it stops accepting applications (owner recruiter only)")
    public ResponseEntity<Void> close(@PathVariable Long id, Authentication auth) {
        jobService.close(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
