package com.smartca.repository;

import com.smartca.entity.ServiceFormTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ServiceFormTemplateRepository
        extends JpaRepository<ServiceFormTemplate, UUID> {

    Optional<ServiceFormTemplate> findByServiceId(UUID serviceId);

    boolean existsByServiceId(UUID serviceId);
}
