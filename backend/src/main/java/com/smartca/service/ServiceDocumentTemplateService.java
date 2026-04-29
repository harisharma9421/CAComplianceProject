package com.smartca.service;

import com.smartca.dto.request.ServiceDocumentTemplateRequest;
import com.smartca.dto.response.ServiceDocumentTemplateResponse;
import com.smartca.entity.ServiceDocumentTemplate;
import com.smartca.entity.ServiceMaster;
import com.smartca.exception.BusinessRuleException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.repository.ServiceDocumentTemplateRepository;
import com.smartca.repository.ServiceMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ServiceDocumentTemplateService {

    private final ServiceDocumentTemplateRepository templateRepository;
    private final ServiceMasterRepository serviceMasterRepository;

    @Transactional(readOnly = true)
    public List<ServiceDocumentTemplateResponse> listForService(UUID serviceId) {
        serviceMasterRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));
        return templateRepository.findByServiceIdOrderByDisplayOrderAsc(serviceId).stream()
                .map(ServiceDocumentTemplateService::toResponse)
                .toList();
    }

    @Transactional
    public ServiceDocumentTemplateResponse create(UUID serviceId,
                                                  ServiceDocumentTemplateRequest req) {
        ServiceMaster service = serviceMasterRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));
        if (templateRepository.existsByServiceIdAndCode(serviceId, req.getCode())) {
            throw new BusinessRuleException("Template code already exists for this service");
        }
        ServiceDocumentTemplate t = ServiceDocumentTemplate.builder()
                .service(service)
                .code(req.getCode())
                .label(req.getLabel())
                .description(req.getDescription())
                .allowedTypes(req.getAllowedTypes())
                .required(Boolean.TRUE.equals(req.getRequired()))
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0)
                .build();
        return toResponse(templateRepository.save(t));
    }

    @Transactional
    public void delete(UUID templateId) {
        if (!templateRepository.existsById(templateId)) {
            throw new ResourceNotFoundException("Template", templateId);
        }
        templateRepository.deleteById(templateId);
    }

    static ServiceDocumentTemplateResponse toResponse(ServiceDocumentTemplate t) {
        return ServiceDocumentTemplateResponse.builder()
                .id(t.getId())
                .code(t.getCode())
                .label(t.getLabel())
                .description(t.getDescription())
                .allowedTypes(t.getAllowedTypes())
                .required(t.getRequired())
                .displayOrder(t.getDisplayOrder())
                .build();
    }
}
