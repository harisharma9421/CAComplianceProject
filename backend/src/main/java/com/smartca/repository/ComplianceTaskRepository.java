package com.smartca.repository;

import com.smartca.entity.ComplianceTask;
import com.smartca.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComplianceTaskRepository extends JpaRepository<ComplianceTask, UUID> {

    Page<ComplianceTask> findByTenantId(UUID tenantId, Pageable pageable);

    Page<ComplianceTask> findByTenantIdAndStatus(UUID tenantId, TaskStatus status, Pageable pageable);

    Optional<ComplianceTask> findByIdAndTenantId(UUID id, UUID tenantId);

    long countByTenantId(UUID tenantId);

    long countByTenantIdAndStatus(UUID tenantId, TaskStatus status);

    List<ComplianceTask> findByTenantIdAndDueDateBeforeAndStatusNot(UUID tenantId, LocalDate date, TaskStatus status);

    Page<ComplianceTask> findByClientUserId(UUID clientUserId, Pageable pageable);
}
