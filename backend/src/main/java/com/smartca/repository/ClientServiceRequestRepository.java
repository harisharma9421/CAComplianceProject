package com.smartca.repository;

import com.smartca.entity.ClientServiceRequest;
import com.smartca.enums.ServiceRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientServiceRequestRepository
        extends JpaRepository<ClientServiceRequest, UUID> {

    Page<ClientServiceRequest> findByClientUserId(UUID clientUserId, Pageable pageable);

    Page<ClientServiceRequest> findByTenantId(UUID tenantId, Pageable pageable);

    Page<ClientServiceRequest> findByTenantIdAndStatus(UUID tenantId,
                                                      ServiceRequestStatus status,
                                                      Pageable pageable);

    Optional<ClientServiceRequest> findByClientUserIdAndTenantIdAndServiceIdAndStatus(
            UUID clientUserId, UUID tenantId, UUID serviceId, ServiceRequestStatus status);
}
