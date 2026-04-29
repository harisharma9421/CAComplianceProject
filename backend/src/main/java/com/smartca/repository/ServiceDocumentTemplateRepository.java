package com.smartca.repository;

import com.smartca.entity.ServiceDocumentTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceDocumentTemplateRepository
        extends JpaRepository<ServiceDocumentTemplate, UUID> {

    List<ServiceDocumentTemplate> findByServiceIdOrderByDisplayOrderAsc(UUID serviceId);

    boolean existsByServiceIdAndCode(UUID serviceId, String code);
}
