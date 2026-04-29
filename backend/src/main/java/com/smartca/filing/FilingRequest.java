package com.smartca.filing;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

/**
 * Inputs handed to a {@link FilingStrategy}. Immutable per filing attempt.
 */
@Data
@Builder
public class FilingRequest {
    private UUID documentId;
    private UUID tenantId;
    private UUID clientUserId;

    /** Stable service code like "GST_FILING", "ITR", "TDS_FILING", etc. */
    private String serviceCode;
    private String serviceName;

    // Verified / extracted taxpayer fields
    private String name;
    private String pan;
    private String gstin;
    private Double amount;

    /** Optional free-form notes captured during CA verification. */
    private String notes;
}
