package com.smartca.dto.response;

import com.smartca.enums.DocumentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private UUID id;
    private UUID tenantId;
    private String tenantName;
    private UUID clientUserId;
    private String clientName;
    private UUID serviceId;
    private String serviceName;
    private String title;
    private String description;
    private String originalFilename;
    private String contentType;
    private Long fileSize;
    private DocumentStatus status;
    private Integer currentVersion;
    private String reviewedNotes;
    private Instant createdAt;
    private Instant updatedAt;
}
