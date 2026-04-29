package com.smartca.repository;

import com.smartca.entity.FormField;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FormFieldRepository
        extends JpaRepository<FormField, UUID> {

    List<FormField> findByFormTemplateIdOrderByDisplayOrderAsc(UUID formTemplateId);

    boolean existsByFormTemplateIdAndFieldKey(UUID formTemplateId, String fieldKey);
}
