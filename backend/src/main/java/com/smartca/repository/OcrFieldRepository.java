package com.smartca.repository;

import com.smartca.entity.OcrField;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OcrFieldRepository
        extends JpaRepository<OcrField, UUID> {

    List<OcrField> findByOcrTemplateIdOrderByDisplayOrderAsc(UUID ocrTemplateId);

    boolean existsByOcrTemplateIdAndFieldKey(UUID ocrTemplateId, String fieldKey);
}
