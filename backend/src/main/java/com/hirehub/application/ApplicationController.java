package com.hirehub.application;

import com.hirehub.application.dto.ApplicationResponse;
import com.hirehub.application.dto.ApplyRequest;
import com.hirehub.application.dto.StatusUpdateRequest;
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
 * Application endpoints — split by role:
 *   CANDIDATE: POST /api/applications (apply), GET /api/applications/mine
 *   RECRUITER: GET /api/applications/job/{jobId} (applicants), PATCH /api/applications/{id}/status
 */
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Apply to jobs and track the hiring pipeline")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Apply to a job (candidate only)")
    public ResponseEntity<ApplicationResponse> apply(@Valid @RequestBody ApplyRequest request, Authentication auth) {
        ApplicationResponse created = applicationService.apply(auth.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "My applications with their current pipeline status (candidate only)")
    public Page<ApplicationResponse> myApplications(
            Authentication auth,
            @PageableDefault(size = 10, sort = "appliedAt") Pageable pageable) {
        return applicationService.myApplications(auth.getName(), pageable);
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "List applicants for one of my jobs (recruiter only)")
    public Page<ApplicationResponse> applicantsForJob(
            @PathVariable Long jobId,
            Authentication auth,
            @PageableDefault(size = 10, sort = "appliedAt") Pageable pageable) {
        return applicationService.applicantsForJob(auth.getName(), jobId, pageable);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Move an applicant through the pipeline: SHORTLISTED/INTERVIEW/OFFER/REJECTED (recruiter only)")
    public ApplicationResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request,
            Authentication auth) {
        return applicationService.updateStatus(auth.getName(), id, request.status());
    }
}
