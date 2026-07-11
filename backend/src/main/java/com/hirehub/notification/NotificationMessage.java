package com.hirehub.notification;

import java.time.Instant;

/**
 * A realtime notification pushed to a single user over WebSocket.
 *
 *  type        e.g. "NEW_APPLICANT" (to recruiter) or "STATUS_CHANGE" (to candidate)
 *  message     human-readable text shown in the UI toast
 *  referenceId the related application id (so the UI can link to it)
 */
public record NotificationMessage(
        String type,
        String message,
        Long referenceId,
        Instant timestamp
) {
    public static NotificationMessage of(String type, String message, Long referenceId) {
        return new NotificationMessage(type, message, referenceId, Instant.now());
    }
}
