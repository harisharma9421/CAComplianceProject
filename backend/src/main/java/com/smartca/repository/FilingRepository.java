package com.smartca.repository;

import com.smartca.entity.Filing;
import com.smartca.enums.FilingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FilingRepository extends JpaRepository<Filing, UUID> {

    Page<Filing> findByTenantId(UUID tenantId, Pageable pageable);

    Page<Filing> findByTenantIdAndStatus(UUID tenantId, FilingStatus status, Pageable pageable);

    Page<Filing> findByClientUserId(UUID clientUserId, Pageable pageable);

    Optional<Filing> findByIdAndTenantId(UUID id, UUID tenantId);

    long countByTenantId(UUID tenantId);

    long countByTenantIdAndStatus(UUID tenantId, FilingStatus status);
}
