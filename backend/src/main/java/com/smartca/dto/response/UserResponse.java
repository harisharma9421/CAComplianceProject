package com.smartca.dto.response;

import com.smartca.enums.Role;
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
public class UserResponse {
    private UUID id;
    private String fullName;
    private String email;
    private String phone;
    private Role role;
    private UUID tenantId;
    private String tenantName;
    private Boolean active;
    private Boolean emailVerified;
    private Instant lastLoginAt;
    private Instant createdAt;
}
