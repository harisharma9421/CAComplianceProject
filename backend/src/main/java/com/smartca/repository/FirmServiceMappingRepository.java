package com.smartca.repository;

import com.smartca.entity.FirmServiceMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FirmServiceMappingRepository extends JpaRepository<FirmServiceMapping, UUID> {

    List<FirmServiceMapping> findByTenantId(UUID tenantId);

    List<FirmServiceMapping> findByTenantIdAndOfferedTrue(UUID tenantId);

    Optional<FirmServiceMapping> findByTenantIdAndServiceId(UUID tenantId, UUID serviceId);

    boolean existsByTenantIdAndServiceIdAndOfferedTrue(UUID tenantId, UUID serviceId);

    long countByTenantIdAndOfferedTrue(UUID tenantId);

    void deleteByTenantIdAndServiceId(UUID tenantId, UUID serviceId);
}
