package com.smartca.dto.response;

import com.smartca.enums.RegistrationStatus;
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
public class FirmRegistrationResponse {
    private UUID id;
    private String firmName;
    private String firmEmail;
    private String firmPhone;
    private String adminFullName;
    private String adminEmail;
    private String registrationNumber;
    private String gstNumber;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String website;
    private RegistrationStatus status;
    private String rejectionReason;
    private Instant reviewedAt;
    private UUID createdTenantId;
    private Instant createdAt;
}
