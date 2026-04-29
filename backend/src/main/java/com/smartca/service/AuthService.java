package com.smartca.service;

import com.smartca.dto.request.LoginRequest;
import com.smartca.dto.response.AuthResponse;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import com.smartca.enums.AuditAction;
import com.smartca.enums.Role;
import com.smartca.enums.TenantStatus;
import com.smartca.exception.ForbiddenException;
import com.smartca.exception.UnauthorizedException;
import com.smartca.repository.UserRepository;
import com.smartca.security.UserPrincipal;
import com.smartca.security.jwt.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.getActive()) {
            throw new ForbiddenException("Account is inactive");
        }

        if (user.getRole() == Role.CA_ADMIN || user.getRole() == Role.CA_STAFF) {
            Tenant tenant = user.getTenant();
            if (tenant == null || tenant.getStatus() != TenantStatus.APPROVED) {
                throw new ForbiddenException("Firm is not approved. Please wait for super admin approval.");
            }
        }

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
            UserPrincipal principal = (UserPrincipal) auth.getPrincipal();

            String accessToken = tokenProvider.generateAccessToken(principal);
            String refreshToken = tokenProvider.generateRefreshToken(principal);

            user.setLastLoginAt(Instant.now());
            user.setFailedLoginAttempts(0);

            auditLogService.record(AuditAction.LOGIN, "User", user.getId(),
                    "User logged in: " + user.getEmail());

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(tokenProvider.getExpirationMs() / 1000)
                    .userId(principal.getId())
                    .email(principal.getEmail())
                    .fullName(user.getFullName())
                    .role(principal.getRole())
                    .tenantId(principal.getTenantId())
                    .tenantName(user.getTenant() != null ? user.getTenant().getFirmName() : null)
                    .build();
        } catch (BadCredentialsException ex) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            throw ex;
        }
    }

    @Transactional
    public AuthResponse refresh(String refreshToken) {
        Claims claims = tokenProvider.parse(refreshToken);
        String type = claims.get("type", String.class);
        if (!"refresh".equals(type)) {
            throw new UnauthorizedException("Not a refresh token");
        }
        UUID userId = UUID.fromString(claims.getSubject());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        UserPrincipal principal = UserPrincipal.from(user);
        String newAccess = tokenProvider.generateAccessToken(principal);
        String newRefresh = tokenProvider.generateRefreshToken(principal);

        return AuthResponse.builder()
                .accessToken(newAccess)
                .refreshToken(newRefresh)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationMs() / 1000)
                .userId(principal.getId())
                .email(principal.getEmail())
                .fullName(user.getFullName())
                .role(principal.getRole())
                .tenantId(principal.getTenantId())
                .tenantName(user.getTenant() != null ? user.getTenant().getFirmName() : null)
                .build();
    }
}
