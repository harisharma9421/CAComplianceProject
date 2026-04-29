package com.smartca.repository;

import com.smartca.entity.OcrFormTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OcrFormTemplateRepository
        extends JpaRepository<OcrFormTemplate, UUID> {

    Optional<OcrFormTemplate> findByCode(String code);

    List<OcrFormTemplate> findByFilingTypeOrderByCreatedAtDesc(String filingType);

    List<OcrFormTemplate> findByServiceIdOrderByCreatedAtDesc(UUID serviceId);

    List<OcrFormTemplate> findByDocumentTypeOrderByCreatedAtDesc(String documentType);

    boolean existsByCode(String code);
}
