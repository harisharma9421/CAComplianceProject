package com.smartca.dto.response;

import com.smartca.enums.ServiceRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientServiceRequestResponse {
    private UUID id;
    private UUID tenantId;
    private String tenantName;
    private UUID clientUserId;
    private String clientName;
    private UUID serviceId;
    private String serviceCode;
    private String serviceName;
    private ServiceRequestStatus status;
    private String notes;
    private Instant submittedAt;
    private Instant completedAt;
    private Instant createdAt;

    // Summary fields — populated when /checklist is not needed
    private int totalRequired;
    private int completedRequired;
    private List<ChecklistItemResponse> items;
}
