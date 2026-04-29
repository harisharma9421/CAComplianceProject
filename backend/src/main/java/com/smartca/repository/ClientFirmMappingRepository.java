package com.smartca.repository;

import com.smartca.entity.ClientFirmMapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClientFirmMappingRepository extends JpaRepository<ClientFirmMapping, UUID> {

    long countByClientUserIdAndActiveTrue(UUID clientUserId);

    Optional<ClientFirmMapping> findByClientUserIdAndTenantId(UUID clientUserId, UUID tenantId);

    boolean existsByClientUserIdAndTenantIdAndActiveTrue(UUID clientUserId, UUID tenantId);

    List<ClientFirmMapping> findByClientUserIdAndActiveTrue(UUID clientUserId);

    Page<ClientFirmMapping> findByTenantIdAndActiveTrue(UUID tenantId, Pageable pageable);

    long countByTenantIdAndActiveTrue(UUID tenantId);

    @Query("select cfm.clientUser.id from ClientFirmMapping cfm where cfm.tenant.id = :tenantId and cfm.active = true")
    List<UUID> findClientIdsByTenantId(@Param("tenantId") UUID tenantId);
}
