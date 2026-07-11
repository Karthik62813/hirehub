package com.hirehub.application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    /** Fast existence check backing the "already applied?" rule. */
    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);

    /** A candidate's applications. @EntityGraph fetches job+candidate in one query (no N+1). */
    @EntityGraph(attributePaths = {"job", "candidate"})
    Page<Application> findByCandidateId(Long candidateId, Pageable pageable);

    /** All applicants for a given job. */
    @EntityGraph(attributePaths = {"job", "candidate"})
    Page<Application> findByJobId(Long jobId, Pageable pageable);
}
