package com.smartca.service;

import com.smartca.dto.response.FilingResponse;
import com.smartca.entity.Filing;
import com.smartca.entity.ServiceMaster;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import com.smartca.enums.AuditAction;
import com.smartca.enums.FilingStatus;
import com.smartca.exception.BusinessRuleException;
import com.smartca.exception.ForbiddenException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.mapper.FilingMapper;
import com.smartca.repository.ClientFirmMappingRepository;
import com.smartca.repository.FilingRepository;
import com.smartca.repository.ServiceMasterRepository;
import com.smartca.repository.TenantRepository;
import com.smartca.repository.UserRepository;
import com.smartca.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FilingService {

    private final FilingRepository filingRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final ServiceMasterRepository serviceRepository;
    private final ClientFirmMappingRepository mappingRepository;
    private final FilingMapper filingMapper;
    private final ServiceManagementService serviceManagementService;
    private final AuditLogService auditLogService;

    @Transactional
    public FilingResponse create(UUID tenantId, UUID clientUserId, UUID serviceId,
                                 String filingType, String period, String financialYear,
                                 LocalDate dueDate, String remarks) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));
        User client = userRepository.findById(clientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientUserId));
        if (!mappingRepository.existsByClientUserIdAndTenantIdAndActiveTrue(client.getId(), tenant.getId())) {
            throw new BusinessRuleException("Client is not linked to this firm");
        }
        ServiceMaster service = null;
        if (serviceId != null) {
            service = serviceRepository.findById(serviceId)
                    .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));
            serviceManagementService.validateFirmOffersService(tenantId, serviceId);
        }

        Filing f = Filing.builder()
                .tenant(tenant)
                .clientUser(client)
                .service(service)
                .filingType(filingType)
                .period(period)
                .financialYear(financialYear)
                .dueDate(dueDate)
                .remarks(remarks)
                .status(FilingStatus.DRAFT)
                .build();
        f = filingRepository.save(f);
        auditLogService.record(AuditAction.CREATE, "Filing", f.getId(),
                "Filing created: " + filingType);
        return filingMapper.toResponse(f);
    }

    @Transactional
    public FilingResponse submit(UUID filingId, String acknowledgementNumber) {
        Filing f = filingRepository.findById(filingId)
                .orElseThrow(() -> new ResourceNotFoundException("Filing", filingId));
        assertFirmOwns(f);
        f.setStatus(FilingStatus.SUBMITTED);
        f.setAcknowledgementNumber(acknowledgementNumber);
        f.setSubmittedAt(Instant.now());
        auditLogService.record(AuditAction.SUBMIT, "Filing", f.getId(),
                "Filing submitted: " + f.getFilingType());
        return filingMapper.toResponse(f);
    }

    @Transactional(readOnly = true)
    public Page<FilingResponse> listForFirm(UUID tenantId, Pageable pageable) {
        return filingRepository.findByTenantId(tenantId, pageable).map(filingMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<FilingResponse> listForClient(UUID clientUserId, Pageable pageable) {
        return filingRepository.findByClientUserId(clientUserId, pageable).map(filingMapper::toResponse);
    }

    private void assertFirmOwns(Filing f) {
        if (SecurityUtils.isSuperAdmin()) return;
        UUID tenantId = SecurityUtils.currentTenantId();
        if (tenantId == null || !f.getTenant().getId().equals(tenantId)) {
            throw new ForbiddenException("Not allowed");
        }
    }
}
