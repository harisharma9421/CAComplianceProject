package com.smartca.service;

import com.smartca.dto.request.FirmServiceSelectionRequest;
import com.smartca.dto.request.ServiceCreateRequest;
import com.smartca.dto.response.FirmServiceResponse;
import com.smartca.dto.response.ServiceResponse;
import com.smartca.entity.FirmServiceMapping;
import com.smartca.entity.ServiceMaster;
import com.smartca.entity.Tenant;
import com.smartca.enums.AuditAction;
import com.smartca.exception.ConflictException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.mapper.ServiceMapper;
import com.smartca.repository.FirmServiceMappingRepository;
import com.smartca.repository.ServiceMasterRepository;
import com.smartca.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceManagementService {

    private final ServiceMasterRepository serviceMasterRepository;
    private final FirmServiceMappingRepository firmServiceRepository;
    private final TenantRepository tenantRepository;
    private final ServiceMapper serviceMapper;
    private final AuditLogService auditLogService;

    @Transactional
    public ServiceResponse createMaster(ServiceCreateRequest req) {
        if (serviceMasterRepository.existsByCodeIgnoreCase(req.getCode())) {
            throw new ConflictException("Service code already exists: " + req.getCode());
        }
        ServiceMaster service = ServiceMaster.builder()
                .code(req.getCode().toUpperCase())
                .name(req.getName())
                .description(req.getDescription())
                .category(req.getCategory())
                .active(true)
                .build();
        service = serviceMasterRepository.save(service);

        auditLogService.record(AuditAction.CREATE, "ServiceMaster", service.getId(),
                "Service created: " + service.getCode());
        return serviceMapper.toResponse(service);
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> listMasters() {
        return serviceMasterRepository.findByActiveTrue()
                .stream().map(serviceMapper::toResponse).toList();
    }

    @Transactional
    public ServiceResponse toggleActive(UUID serviceId, boolean active) {
        ServiceMaster s = serviceMasterRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));
        s.setActive(active);
        return serviceMapper.toResponse(s);
    }

    @Transactional
    public List<FirmServiceResponse> selectForFirm(UUID tenantId, FirmServiceSelectionRequest req) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));

        for (FirmServiceSelectionRequest.FirmServiceItem item : req.getServices()) {
            ServiceMaster service = serviceMasterRepository.findById(item.getServiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service", item.getServiceId()));

            FirmServiceMapping mapping = firmServiceRepository
                    .findByTenantIdAndServiceId(tenantId, service.getId())
                    .orElse(FirmServiceMapping.builder()
                            .tenant(tenant)
                            .service(service)
                            .build());

            mapping.setBasePrice(item.getBasePrice());
            mapping.setCustomNotes(item.getCustomNotes());
            mapping.setOffered(item.getOffered() == null ? Boolean.TRUE : item.getOffered());
            firmServiceRepository.save(mapping);
        }

        auditLogService.record(AuditAction.UPDATE, "FirmServiceMapping", tenantId,
                "Firm services updated: count=" + req.getServices().size());

        return listForFirm(tenantId);
    }

    @Transactional(readOnly = true)
    public List<FirmServiceResponse> listForFirm(UUID tenantId) {
        return firmServiceRepository.findByTenantId(tenantId)
                .stream().map(serviceMapper::toFirmServiceResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<FirmServiceResponse> listOfferedByFirm(UUID tenantId) {
        return firmServiceRepository.findByTenantIdAndOfferedTrue(tenantId)
                .stream().map(serviceMapper::toFirmServiceResponse).toList();
    }

    @Transactional
    public void removeFromFirm(UUID tenantId, UUID serviceId) {
        FirmServiceMapping mapping = firmServiceRepository.findByTenantIdAndServiceId(tenantId, serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("FirmServiceMapping not found"));
        firmServiceRepository.delete(mapping);
        auditLogService.record(AuditAction.DELETE, "FirmServiceMapping", mapping.getId(),
                "Service removed from firm: " + serviceId);
    }

    @Transactional(readOnly = true)
    public void validateFirmOffersService(UUID tenantId, UUID serviceId) {
        if (serviceId == null) return;
        boolean offered = firmServiceRepository.existsByTenantIdAndServiceIdAndOfferedTrue(tenantId, serviceId);
        if (!offered) {
            throw new ConflictException("The firm does not offer the requested service");
        }
    }
}
