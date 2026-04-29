package com.smartca.security;

import com.smartca.enums.Role;
import com.smartca.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static UserPrincipal currentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof UserPrincipal up)) {
            throw new UnauthorizedException("No authenticated user");
        }
        return up;
    }

    public static UUID currentUserId() {
        return currentPrincipal().getId();
    }

    public static UUID currentTenantId() {
        return currentPrincipal().getTenantId();
    }

    public static Role currentRole() {
        return currentPrincipal().getRole();
    }

    public static boolean isSuperAdmin() {
        return currentRole() == Role.SUPER_ADMIN;
    }

    public static boolean isClient() {
        return currentRole() == Role.CLIENT;
    }

    public static boolean isFirmUser() {
        Role r = currentRole();
        return r == Role.CA_ADMIN || r == Role.CA_STAFF;
    }
}
