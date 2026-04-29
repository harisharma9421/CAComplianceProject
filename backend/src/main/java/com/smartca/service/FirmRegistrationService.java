package com.smartca.service;

import com.smartca.dto.request.FirmApprovalRequest;
import com.smartca.dto.request.FirmRegistrationRequestDto;
import com.smartca.dto.response.FirmRegistrationResponse;
import com.smartca.entity.FirmRegistrationRequest;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import com.smartca.enums.AuditAction;
import com.smartca.enums.NotificationType;
import com.smartca.enums.RegistrationStatus;
import com.smartca.enums.Role;
import com.smartca.enums.TenantStatus;
import com.smartca.exception.ConflictException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.mapper.FirmRegistrationMapper;
import com.smartca.repository.FirmRegistrationRequestRepository;
import com.smartca.repository.TenantRepository;
import com.smartca.repository.UserRepository;
import com.smartca.security.SecurityUtils;
import com.smartca.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FirmRegistrationService {

    private final FirmRegistrationRequestRepository registrationRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FirmRegistrationMapper mapper;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Transactional
    public FirmRegistrationResponse submit(FirmRegistrationRequestDto dto) {
        if (tenantRepository.existsByFirmEmailIgnoreCase(dto.getFirmEmail())) {
            throw new ConflictException("A firm with this email already exists");
        }
        if (registrationRepository.existsByFirmEmailIgnoreCaseAndStatus(dto.getFirmEmail(), RegistrationStatus.PENDING)) {
            throw new ConflictException("A pending registration already exists for this firm email");
        }
        if (userRepository.existsByEmailIgnoreCase(dto.getAdminEmail())) {
            throw new ConflictException("A user with this admin email already exists");
        }
        if (registrationRepository.existsByAdminEmailIgnoreCaseAndStatus(dto.getAdminEmail(), RegistrationStatus.PENDING)) {
            throw new ConflictException("A pending registration already exists for this admin email");
        }

        FirmRegistrationRequest entity = FirmRegistrationRequest.builder()
                .firmName(dto.getFirmName())
                .firmEmail(dto.getFirmEmail())
                .firmPhone(dto.getFirmPhone())
                .adminFullName(dto.getAdminFullName())
                .adminEmail(dto.getAdminEmail())
                .adminPasswordHash(passwordEncoder.encode(dto.getAdminPassword()))
                .registrationNumber(dto.getRegistrationNumber())
                .gstNumber(dto.getGstNumber())
                .address(dto.getAddress())
                .city(dto.getCity())
                .state(dto.getState())
                .country(dto.getCountry())
                .postalCode(dto.getPostalCode())
                .website(dto.getWebsite())
                .status(RegistrationStatus.PENDING)
                .build();

        FirmRegistrationRequest saved = registrationRepository.save(entity);
        auditLogService.record(AuditAction.CREATE, "FirmRegistrationRequest", saved.getId(),
                "Firm registration submitted: " + dto.getFirmName());

        notifyAllSuperAdmins(
                "New firm registration",
                "A new firm '" + dto.getFirmName() + "' has submitted a registration request.",
                saved.getId());

        log.info("Firm registration submitted: firm={} admin={}", dto.getFirmEmail(), dto.getAdminEmail());
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<FirmRegistrationResponse> list(RegistrationStatus status, Pageable pageable) {
        Page<FirmRegistrationRequest> page = (status != null)
                ? registrationRepository.findByStatus(status, pageable)
                : registrationRepository.findAll(pageable);
        return page.map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public FirmRegistrationResponse get(UUID id) {
        return registrationRepository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("FirmRegistrationRequest", id));
    }

    @Transactional
    public FirmRegistrationResponse approve(UUID requestId) {
        FirmRegistrationRequest req = registrationRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("FirmRegistrationRequest", requestId));

        if (req.getStatus() != RegistrationStatus.PENDING) {
            throw new ConflictException("Registration is not pending");
        }

        String baseSlug = SlugUtil.toSlug(req.getFirmName());
        String slug = ensureUniqueSlug(baseSlug);

        Tenant tenant = Tenant.builder()
                .firmName(req.getFirmName())
                .slug(slug)
                .firmEmail(req.getFirmEmail())
                .firmPhone(req.getFirmPhone())
                .registrationNumber(req.getRegistrationNumber())
                .gstNumber(req.getGstNumber())
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .country(req.getCountry())
                .postalCode(req.getPostalCode())
                .website(req.getWebsite())
                .status(TenantStatus.APPROVED)
                .approvedAt(Instant.now())
                .approvedBy(SecurityUtils.currentUserId())
                .build();
        tenant = tenantRepository.save(tenant);

        User admin = User.builder()
                .fullName(req.getAdminFullName())
                .email(req.getAdminEmail())
                .passwordHash(req.getAdminPasswordHash())
                .role(Role.CA_ADMIN)
                .tenant(tenant)
                .active(true)
                .emailVerified(true)
                .failedLoginAttempts(0)
                .build();
        admin = userRepository.save(admin);

        req.setStatus(RegistrationStatus.APPROVED);
        req.setReviewedAt(Instant.now());
        req.setReviewedBy(SecurityUtils.currentUserId());
        req.setCreatedTenant(tenant);

        auditLogService.record(AuditAction.APPROVE, "FirmRegistrationRequest", requestId,
                "Firm registration approved: " + tenant.getFirmName());

        notificationService.push(admin, tenant, NotificationType.APPROVAL,
                "Firm Approved",
                "Your firm '" + tenant.getFirmName() + "' has been approved. You can now log in.",
                tenant.getId(), null);

        log.info("Firm registration approved: firm={} tenantId={}", tenant.getFirmName(), tenant.getId());
        return mapper.toResponse(req);
    }

    @Transactional
    public FirmRegistrationResponse reject(UUID requestId, FirmApprovalRequest body) {
        FirmRegistrationRequest req = registrationRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("FirmRegistrationRequest", requestId));

        if (req.getStatus() != RegistrationStatus.PENDING) {
            throw new ConflictException("Registration is not pending");
        }

        req.setStatus(RegistrationStatus.REJECTED);
        req.setRejectionReason(body.getRejectionReason());
        req.setReviewedAt(Instant.now());
        req.setReviewedBy(SecurityUtils.currentUserId());

        auditLogService.record(AuditAction.REJECT, "FirmRegistrationRequest", requestId,
                "Firm registration rejected: " + req.getFirmName());

        log.info("Firm registration rejected: firm={}", req.getFirmName());
        return mapper.toResponse(req);
    }

    private String ensureUniqueSlug(String base) {
        String candidate = base;
        int i = 1;
        while (tenantRepository.existsBySlug(candidate)) {
            candidate = base + "-" + i++;
        }
        return candidate;
    }

    private void notifyAllSuperAdmins(String title, String message, UUID referenceId) {
        List<User> superAdmins = userRepository.findByRoleAndActiveTrue(Role.SUPER_ADMIN);
        for (User sa : superAdmins) {
            notificationService.push(sa, null, NotificationType.REGISTRATION,
                    title, message, referenceId, null);
        }
    }
}
