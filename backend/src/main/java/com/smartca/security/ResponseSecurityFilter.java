package com.smartca.security;

import com.smartca.dto.response.ClientResponse;
import com.smartca.dto.response.UserResponse;
import com.smartca.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Filters sensitive information from API responses based on user role.
 * Ensures that clients can't see information they shouldn't have access to.
 */
@Component
@RequiredArgsConstructor
public class ResponseSecurityFilter {

    /**
     * Filter client response based on viewing user's role.
     * - SUPER_ADMIN can see all fields
     * - CA_ADMIN/CA_STAFF can see all fields of their linked clients
     * - CLIENT can only see their own data without sensitive fields
     */
    public ClientResponse filterClientResponse(ClientResponse response, Role viewingUserRole, String viewingUserId) {
        // Super admin can see everything
        if (Role.SUPER_ADMIN.equals(viewingUserRole)) {
            return response;
        }

        // CA staff/admin can see client PAN and GST (for KYC/compliance)
        if (Role.CA_ADMIN.equals(viewingUserRole) || Role.CA_STAFF.equals(viewingUserRole)) {
            return response;
        }

        // CLIENT users should not see other clients' sensitive data
        // This should be enforced at the API level, but filter as safety measure
        if (Role.CLIENT.equals(viewingUserRole)) {
            // If viewing own profile, return full data
            if (response.getUserId().toString().equals(viewingUserId)) {
                return response;
            }
            // If viewing another client, redact sensitive fields
            return ClientResponse.builder()
                    .userId(response.getUserId())
                    .fullName(response.getFullName())
                    .email(response.getEmail())
                    .phone(response.getPhone())
                    .active(response.getActive())
                    // PAN and GST are NOT returned for other clients
                    .businessName(response.getBusinessName())
                    .businessType(response.getBusinessType())
                    .city(response.getCity())
                    .state(response.getState())
                    .linkedFirmIds(response.getLinkedFirmIds())
                    .createdAt(response.getCreatedAt())
                    .build();
        }

        return response;
    }

    /**
     * Filter user response based on viewing user's role.
     * Redact sensitive role/tenant info for client-facing responses.
     */
    public UserResponse filterUserResponse(UserResponse response, Role viewingUserRole) {
        // Super admin and CA staff can see all
        if (Role.SUPER_ADMIN.equals(viewingUserRole) || 
            Role.CA_ADMIN.equals(viewingUserRole) || 
            Role.CA_STAFF.equals(viewingUserRole)) {
            return response;
        }

        // CLIENT users should not see role/tenant info of other users
        if (Role.CLIENT.equals(viewingUserRole)) {
            return UserResponse.builder()
                    .id(response.getId())
                    .fullName(response.getFullName())
                    .email(response.getEmail())
                    .phone(response.getPhone())
                    .active(response.getActive())
                    .emailVerified(response.getEmailVerified())
                    // Role and tenantId/tenantName are NOT returned for clients
                    .createdAt(response.getCreatedAt())
                    .build();
        }

        return response;
    }

    /**
     * Check if a user can view another user's sensitive data
     */
    public boolean canViewSensitiveData(Role viewingUserRole, String viewingUserId, String targetUserId) {
        // Super admin can view all
        if (Role.SUPER_ADMIN.equals(viewingUserRole)) {
            return true;
        }

        // CA staff/admin can view their clients' data
        if (Role.CA_ADMIN.equals(viewingUserRole) || Role.CA_STAFF.equals(viewingUserRole)) {
            return true;
        }

        // Users can only view their own sensitive data
        return viewingUserId.equals(targetUserId);
    }
}
