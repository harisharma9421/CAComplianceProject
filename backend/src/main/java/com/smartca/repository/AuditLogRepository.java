package com.smartca.repository;

import com.smartca.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    Page<AuditLog> findByTenantIdOrderByOccurredAtDesc(UUID tenantId, Pageable pageable);

    Page<AuditLog> findByActorUserIdOrderByOccurredAtDesc(UUID actorUserId, Pageable pageable);
}
