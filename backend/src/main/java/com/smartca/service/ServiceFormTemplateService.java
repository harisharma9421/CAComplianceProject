package com.smartca.service;

import com.smartca.dto.request.FormFieldRequest;
import com.smartca.dto.request.ServiceFormTemplateRequest;
import com.smartca.dto.response.FormFieldResponse;
import com.smartca.dto.response.ServiceFormTemplateResponse;
import com.smartca.entity.FormField;
import com.smartca.entity.ServiceFormTemplate;
import com.smartca.entity.ServiceMaster;
import com.smartca.exception.BusinessRuleException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.repository.FormFieldRepository;
import com.smartca.repository.ServiceFormTemplateRepository;
import com.smartca.repository.ServiceMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ServiceFormTemplateService {

    private final ServiceFormTemplateRepository formTemplateRepository;
    private final FormFieldRepository fieldRepository;
    private final ServiceMasterRepository serviceMasterRepository;

    @Transactional(readOnly = true)
    public ServiceFormTemplateResponse getByServiceId(UUID serviceId) {
        serviceMasterRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));
        
        ServiceFormTemplate template = formTemplateRepository.findByServiceId(serviceId)
                .orElseThrow(() -> new BusinessRuleException("No form template defined for this service"));
        
        return toResponse(template);
    }

    @Transactional(readOnly = true)
    public ServiceFormTemplateResponse getById(UUID formTemplateId) {
        ServiceFormTemplate template = formTemplateRepository.findById(formTemplateId)
                .orElseThrow(() -> new ResourceNotFoundException("Form Template", formTemplateId));
        return toResponse(template);
    }

    @Transactional
    public ServiceFormTemplateResponse createOrUpdate(UUID serviceId, ServiceFormTemplateRequest req) {
        ServiceMaster service = serviceMasterRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));

        ServiceFormTemplate template = formTemplateRepository.findByServiceId(serviceId)
                .orElse(ServiceFormTemplate.builder().service(service).build());

        template.setTitle(req.getTitle());
        template.setDescription(req.getDescription());
        template.setInstructions(req.getInstructions());
        if (req.getActive() != null) {
            template.setActive(req.getActive());
        }

        template = formTemplateRepository.save(template);
        return toResponse(template);
    }

    @Transactional
    public FormFieldResponse addField(UUID formTemplateId, FormFieldRequest req) {
        ServiceFormTemplate template = formTemplateRepository.findById(formTemplateId)
                .orElseThrow(() -> new ResourceNotFoundException("Form Template", formTemplateId));

        if (fieldRepository.existsByFormTemplateIdAndFieldKey(formTemplateId, req.getFieldKey())) {
            throw new BusinessRuleException("Field key already exists in this form");
        }

        FormField field = FormField.builder()
                .formTemplate(template)
                .fieldKey(req.getFieldKey())
                .label(req.getLabel())
                .placeholder(req.getPlaceholder())
                .description(req.getDescription())
                .fieldType(req.getFieldType())
                .validationPattern(req.getValidationPattern())
                .validationMessage(req.getValidationMessage())
                .options(req.getOptions())
                .required(req.getRequired() != null ? req.getRequired() : false)
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0)
                .visibilityCondition(req.getVisibilityCondition())
                .active(req.getActive() != null ? req.getActive() : true)
                .build();

        field = fieldRepository.save(field);
        return toFieldResponse(field);
    }

    @Transactional
    public FormFieldResponse updateField(UUID fieldId, FormFieldRequest req) {
        FormField field = fieldRepository.findById(fieldId)
                .orElseThrow(() -> new ResourceNotFoundException("Form Field", fieldId));

        field.setLabel(req.getLabel());
        field.setPlaceholder(req.getPlaceholder());
        field.setDescription(req.getDescription());
        field.setFieldType(req.getFieldType());
        field.setValidationPattern(req.getValidationPattern());
        field.setValidationMessage(req.getValidationMessage());
        field.setOptions(req.getOptions());
        field.setRequired(req.getRequired() != null ? req.getRequired() : false);
        field.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0);
        field.setVisibilityCondition(req.getVisibilityCondition());
        if (req.getActive() != null) {
            field.setActive(req.getActive());
        }

        field = fieldRepository.save(field);
        return toFieldResponse(field);
    }

    @Transactional
    public void deleteField(UUID fieldId) {
        if (!fieldRepository.existsById(fieldId)) {
            throw new ResourceNotFoundException("Form Field", fieldId);
        }
        fieldRepository.deleteById(fieldId);
    }

    @Transactional
    public void deleteFormTemplate(UUID formTemplateId) {
        if (!formTemplateRepository.existsById(formTemplateId)) {
            throw new ResourceNotFoundException("Form Template", formTemplateId);
        }
        formTemplateRepository.deleteById(formTemplateId);
    }

    private ServiceFormTemplateResponse toResponse(ServiceFormTemplate template) {
        List<FormFieldResponse> fields = fieldRepository
                .findByFormTemplateIdOrderByDisplayOrderAsc(template.getId())
                .stream()
                .map(this::toFieldResponse)
                .toList();

        return ServiceFormTemplateResponse.builder()
                .id(template.getId())
                .serviceId(template.getService().getId())
                .title(template.getTitle())
                .description(template.getDescription())
                .instructions(template.getInstructions())
                .fields(fields)
                .active(template.getActive())
                .build();
    }

    private FormFieldResponse toFieldResponse(FormField field) {
        return FormFieldResponse.builder()
                .id(field.getId())
                .fieldKey(field.getFieldKey())
                .label(field.getLabel())
                .placeholder(field.getPlaceholder())
                .description(field.getDescription())
                .fieldType(field.getFieldType())
                .validationPattern(field.getValidationPattern())
                .validationMessage(field.getValidationMessage())
                .options(field.getOptions())
                .required(field.getRequired())
                .displayOrder(field.getDisplayOrder())
                .visibilityCondition(field.getVisibilityCondition())
                .active(field.getActive())
                .build();
    }
}
