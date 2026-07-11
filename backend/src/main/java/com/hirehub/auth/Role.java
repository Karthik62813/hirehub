package com.hirehub.auth;

/**
 * The three actors in an Applicant Tracking System.
 * Stored in the DB as a String (see @Enumerated(EnumType.STRING) on the User entity)
 * and mapped to Spring Security authorities as "ROLE_CANDIDATE", "ROLE_RECRUITER", "ROLE_ADMIN".
 */
public enum Role {
    CANDIDATE,   // applies to jobs
    RECRUITER,   // posts jobs, moves applicants through the hiring pipeline
    ADMIN        // full access
}
