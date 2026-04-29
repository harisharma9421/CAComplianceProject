package com.smartca.repository;

import com.smartca.entity.ClientDocumentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientDocumentSubmissionRepository
        extends JpaRepository<ClientDocumentSubmission, UUID> {

    List<ClientDocumentSubmission> findByRequestId(UUID requestId);

    Optional<ClientDocumentSubmission> findByRequestIdAndTemplateId(UUID requestId, UUID templateId);

    long countByRequestId(UUID requestId);
}
