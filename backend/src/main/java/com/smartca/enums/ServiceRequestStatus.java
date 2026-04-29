package com.smartca.enums;

/**
 * Lifecycle of a client's request against a firm for a particular service.
 *
 * DRAFT         → created, client is still uploading documents
 * SUBMITTED     → client finished uploading; firm to review
 * UNDER_REVIEW  → firm is reviewing uploads
 * COMPLETED     → firm has completed the work
 * CANCELLED     → client or firm cancelled the request
 */
public enum ServiceRequestStatus {
    DRAFT,
    SUBMITTED,
    UNDER_REVIEW,
    COMPLETED,
    CANCELLED
}
