package com.smartca.dto.response;

import com.smartca.enums.TenantStatus;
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
public class TenantResponse {
    private UUID id;
    private String firmName;
    private String slug;
    private String firmEmail;
    private String firmPhone;
    private String registrationNumber;
    private String gstNumber;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String website;
    private TenantStatus status;
    private Instant approvedAt;
    private String rejectionReason;
    private Instant createdAt;
}
