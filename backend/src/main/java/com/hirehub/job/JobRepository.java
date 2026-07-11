package com.hirehub.job;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobRepository extends JpaRepository<Job, Long> {

    /**
     * Recruiter's own postings.
     * @EntityGraph tells JPA to fetch the 'recruiter' association in the SAME query,
     * avoiding the classic N+1 problem (1 query for jobs + N queries for each recruiter).
     */
    @EntityGraph(attributePaths = "recruiter")
    Page<Job> findByRecruiterId(Long recruiterId, Pageable pageable);

    /**
     * Public keyword search over OPEN jobs (title / location / skills), paginated.
     *
     * - JOIN FETCH j.recruiter -> load the recruiter in one query (no N+1).
     * - We provide a separate countQuery because JOIN FETCH + pagination needs an explicit count.
     * - ':q IS NULL OR ...' means: no keyword -> return all open jobs; keyword -> filter.
     *
     * NOTE (great interview point): "LIKE '%keyword%'" cannot use a normal DB index, so it does a
     * full scan. At high volume (JobAlign-style) you'd move this to Elasticsearch full-text search.
     */
    @Query(value = """
            SELECT j FROM Job j JOIN FETCH j.recruiter
            WHERE j.status = com.hirehub.job.JobStatus.OPEN
              AND (:q IS NULL
                   OR LOWER(j.title)    LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(j.location) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(j.skills)   LIKE LOWER(CONCAT('%', :q, '%')))
            """,
            countQuery = """
            SELECT COUNT(j) FROM Job j
            WHERE j.status = com.hirehub.job.JobStatus.OPEN
              AND (:q IS NULL
                   OR LOWER(j.title)    LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(j.location) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(j.skills)   LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<Job> search(@Param("q") String q, Pageable pageable);
}
