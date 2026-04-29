package com.smartca.service;

import com.smartca.entity.AuditLog;
import com.smartca.enums.AuditAction;
import com.smartca.repository.AuditLogRepository;
import com.smartca.security.SecurityUtils;
import com.smartca.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectProvider<HttpServletRequest> requestProvider;

    @Async("taskExecutor")
    public void record(AuditAction action, String entityType, UUID entityId, String description) {
        try {
            UserPrincipal principal = null;
            try {
                principal = SecurityUtils.currentPrincipal();
            } catch (Exception ignore) {
                // Unauthenticated contexts (e.g., registration)
            }

            AuditLog log = AuditLog.builder()
                    .actorUserId(principal != null ? principal.getId() : null)
                    .actorEmail(principal != null ? principal.getEmail() : null)
                    .tenantId(principal != null ? principal.getTenantId() : null)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .description(description)
                    .occurredAt(Instant.now())
                    .build();

            HttpServletRequest req = requestProvider.getIfAvailable();
            if (req != null) {
                log.setIpAddress(resolveIp(req));
                log.setUserAgent(req.getHeader("User-Agent"));
            }
            auditLogRepository.save(log);
        } catch (Exception ex) {
            AuditLogService.log.warn("Failed to persist audit log: {}", ex.getMessage());
        }
    }

    private String resolveIp(HttpServletRequest req) {
        String header = req.getHeader("X-Forwarded-For");
        if (header != null && !header.isBlank()) {
            return header.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }
}
