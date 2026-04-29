package com.smartca.repository;

import com.smartca.entity.ServiceMaster;
import com.smartca.enums.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ServiceMasterRepository extends JpaRepository<ServiceMaster, UUID> {

    Optional<ServiceMaster> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<ServiceMaster> findByActiveTrue();

    List<ServiceMaster> findByCategoryAndActiveTrue(ServiceCategory category);
}
