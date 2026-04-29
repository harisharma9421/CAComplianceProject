package com.smartca.filing;

import lombok.Builder;
import lombok.Data;

/**
 * Outcome of a single filing attempt.
 *
 * <p>Terminal states are {@code SUCCESS} and {@code FAILURE}. A strategy
 * that is still working should not return a result — it should run
 * synchronously inside its time budget and either complete or throw.</p>
 */
@Data
@Builder
public class FilingResult {
    public enum Outcome { SUCCESS, FAILURE }

    private Outcome outcome;

    /** Gateway acknowledgement ID (e.g. GST ARN, CIN, ITR ref). */
    private String acknowledgementId;

    /** A shorter reference number (e.g. "REF-XXXXXXXX"). */
    private String referenceNumber;

    /** Human-readable service-specific success/failure message. */
    private String message;

    /** Error detail when outcome is FAILURE. */
    private String errorMessage;
}
