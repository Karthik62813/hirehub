package com.hirehub.application;

/**
 * The stages of the hiring pipeline — the heart of an Applicant Tracking System.
 * A recruiter moves each candidate through: APPLIED -> SHORTLISTED -> INTERVIEW -> OFFER (or REJECTED).
 */
public enum ApplicationStatus {
    APPLIED,
    SHORTLISTED,
    INTERVIEW,
    OFFER,
    REJECTED
}
