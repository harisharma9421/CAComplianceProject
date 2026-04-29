package com.smartca.dto.response;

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
public class ClientResponse {
    private UUID userId;
    private String fullName;
    private String email;
    private String phone;
    private Boolean active;
    private String panNumber;
    private String gstNumber;
    private String businessName;
    private String businessType;
    private String city;
    private String state;
    private List<UUID> linkedFirmIds;
    private Instant createdAt;
}
