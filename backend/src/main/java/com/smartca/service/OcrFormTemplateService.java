package com.smartca.service;

import com.smartca.dto.request.OcrFieldRequest;
import com.smartca.dto.request.OcrFormTemplateRequest;
import com.smartca.dto.response.OcrFieldResponse;
import com.smartca.dto.response.OcrFormTemplateResponse;
import com.smartca.entity.OcrField;
import com.smartca.entity.OcrFormTemplate;
import com.smartca.entity.ServiceMaster;
import com.smartca.exception.BusinessRuleException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.repository.OcrFieldRepository;
import com.smartca.repository.OcrFormTemplateRepository;
import com.smartca.repository.ServiceMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OcrFormTemplateService {

    private final OcrFormTemplateRepository ocrTemplateRepository;
    private final OcrFieldRepository ocrFieldRepository;
    private final ServiceMasterRepository serviceMasterRepository;

    @Transactional(readOnly = true)
    public OcrFormTemplateResponse getByCode(String code) {
        OcrFormTemplate template = ocrTemplateRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("OCR Template", code));
        return toResponse(template);
    }

    @Transactional(readOnly = true)
    public OcrFormTemplateResponse getById(UUID templateId) {
        OcrFormTemplate template = ocrTemplateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("OCR Template", templateId));
        return toResponse(template);
    }

    @Transactional(readOnly = true)
    public List<OcrFormTemplateResponse> getByFilingType(String filingType) {
        return ocrTemplateRepository.findByFilingTypeOrderByCreatedAtDesc(filingType)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OcrFormTemplateResponse> getByServiceId(UUID serviceId) {
        serviceMasterRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));
        
        return ocrTemplateRepository.findByServiceIdOrderByCreatedAtDesc(serviceId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OcrFormTemplateResponse> getByDocumentType(String documentType) {
        return ocrTemplateRepository.findByDocumentTypeOrderByCreatedAtDesc(documentType)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OcrFormTemplateResponse create(OcrFormTemplateRequest req) {
        if (ocrTemplateRepository.existsByCode(req.getCode())) {
            throw new BusinessRuleException("OCR Template code already exists");
        }

        ServiceMaster service = null;
        if (req.getServiceId() != null) {
            service = serviceMasterRepository.findById(req.getServiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service", req.getServiceId()));
        }

        OcrFormTemplate template = OcrFormTemplate.builder()
                .code(req.getCode())
                .name(req.getName())
                .description(req.getDescription())
                .service(service)
                .filingType(req.getFilingType())
                .documentType(req.getDocumentType())
                .active(req.getActive() != null ? req.getActive() : true)
                .build();

        template = ocrTemplateRepository.save(template);
        return toResponse(template);
    }

    @Transactional
    public OcrFormTemplateResponse update(UUID templateId, OcrFormTemplateRequest req) {
        OcrFormTemplate template = ocrTemplateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("OCR Template", templateId));

        template.setName(req.getName());
        template.setDescription(req.getDescription());
        template.setFilingType(req.getFilingType());
        template.setDocumentType(req.getDocumentType());
        if (req.getActive() != null) {
            template.setActive(req.getActive());
        }

        template = ocrTemplateRepository.save(template);
        return toResponse(template);
    }

    @Transactional
    public OcrFieldResponse addField(UUID templateId, OcrFieldRequest req) {
        OcrFormTemplate template = ocrTemplateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("OCR Template", templateId));

        if (ocrFieldRepository.existsByOcrTemplateIdAndFieldKey(templateId, req.getFieldKey())) {
            throw new BusinessRuleException("Field key already exists in this OCR template");
        }

        OcrField field = OcrField.builder()
                .ocrTemplate(template)
                .fieldKey(req.getFieldKey())
                .label(req.getLabel())
                .description(req.getDescription())
                .dataType(req.getDataType())
                .validationPattern(req.getValidationPattern())
                .validationMessage(req.getValidationMessage())
                .required(req.getRequired() != null ? req.getRequired() : true)
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0)
                .helpText(req.getHelpText())
                .active(req.getActive() != null ? req.getActive() : true)
                .build();

        field = ocrFieldRepository.save(field);
        return toOcrFieldResponse(field);
    }

    @Transactional
    public OcrFieldResponse updateField(UUID fieldId, OcrFieldRequest req) {
        OcrField field = ocrFieldRepository.findById(fieldId)
                .orElseThrow(() -> new ResourceNotFoundException("OCR Field", fieldId));

        field.setLabel(req.getLabel());
        field.setDescription(req.getDescription());
        field.setDataType(req.getDataType());
        field.setValidationPattern(req.getValidationPattern());
        field.setValidationMessage(req.getValidationMessage());
        field.setRequired(req.getRequired() != null ? req.getRequired() : true);
        field.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0);
        field.setHelpText(req.getHelpText());
        if (req.getActive() != null) {
            field.setActive(req.getActive());
        }

        field = ocrFieldRepository.save(field);
        return toOcrFieldResponse(field);
    }

    @Transactional
    public void deleteField(UUID fieldId) {
        if (!ocrFieldRepository.existsById(fieldId)) {
            throw new ResourceNotFoundException("OCR Field", fieldId);
        }
        ocrFieldRepository.deleteById(fieldId);
    }

    @Transactional
    public void deleteTemplate(UUID templateId) {
        if (!ocrTemplateRepository.existsById(templateId)) {
            throw new ResourceNotFoundException("OCR Template", templateId);
        }
        ocrTemplateRepository.deleteById(templateId);
    }

    private OcrFormTemplateResponse toResponse(OcrFormTemplate template) {
        List<OcrFieldResponse> fields = ocrFieldRepository
                .findByOcrTemplateIdOrderByDisplayOrderAsc(template.getId())
                .stream()
                .map(this::toOcrFieldResponse)
                .toList();

        return OcrFormTemplateResponse.builder()
                .id(template.getId())
                .code(template.getCode())
                .name(template.getName())
                .description(template.getDescription())
                .serviceId(template.getService() != null ? template.getService().getId() : null)
                .filingType(template.getFilingType())
                .documentType(template.getDocumentType())
                .fields(fields)
                .active(template.getActive())
                .build();
    }

    private OcrFieldResponse toOcrFieldResponse(OcrField field) {
        return OcrFieldResponse.builder()
                .id(field.getId())
                .fieldKey(field.getFieldKey())
                .label(field.getLabel())
                .description(field.getDescription())
                .dataType(field.getDataType())
                .validationPattern(field.getValidationPattern())
                .validationMessage(field.getValidationMessage())
                .required(field.getRequired())
                .displayOrder(field.getDisplayOrder())
                .helpText(field.getHelpText())
                .active(field.getActive())
                .build();
    }
}
