package com.smartca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** A checklist row the UI renders: template + current upload (if any). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChecklistItemResponse {
    private UUID templateId;
    private String code;
    private String label;
    private String description;
    private String allowedTypes;
    private Boolean required;
    private Integer displayOrder;

    private boolean submitted;
    private UUID documentId;
    private String documentTitle;
    private String originalFilename;
    private Long fileSize;
    private Instant uploadedAt;
    private String ocrStatus;
}
