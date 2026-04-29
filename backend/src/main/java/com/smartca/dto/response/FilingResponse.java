package com.smartca.dto.response;

import com.smartca.enums.FilingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilingResponse {
    private UUID id;
    private UUID tenantId;
    private UUID clientUserId;
    private String clientName;
    private UUID serviceId;
    private String serviceName;
    private String filingType;
    private String period;
    private String financialYear;
    private String referenceNumber;
    private String acknowledgementNumber;
    private FilingStatus status;
    private LocalDate dueDate;
    private Instant submittedAt;
    private String remarks;
    private Instant createdAt;
}
