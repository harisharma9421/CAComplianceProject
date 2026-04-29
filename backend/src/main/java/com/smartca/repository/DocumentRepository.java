package com.smartca.repository;

import com.smartca.entity.Document;
import com.smartca.enums.DocumentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {

    Page<Document> findByTenantId(UUID tenantId, Pageable pageable);

    Page<Document> findByClientUserId(UUID clientUserId, Pageable pageable);

    Page<Document> findByTenantIdAndClientUserId(UUID tenantId, UUID clientUserId, Pageable pageable);

    Optional<Document> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<Document> findByIdAndClientUserId(UUID id, UUID clientUserId);

    long countByTenantId(UUID tenantId);

    long countByTenantIdAndStatus(UUID tenantId, DocumentStatus status);
}
