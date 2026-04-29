package com.smartca.service;

import com.smartca.config.AppProperties;
import com.smartca.dto.request.ClientRegisterRequest;
import com.smartca.dto.request.LinkFirmsRequest;
import com.smartca.dto.response.ClientResponse;
import com.smartca.entity.ClientFirmMapping;
import com.smartca.entity.ClientProfile;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import com.smartca.enums.AuditAction;
import com.smartca.enums.NotificationType;
import com.smartca.enums.Role;
import com.smartca.enums.TenantStatus;
import com.smartca.exception.BusinessRuleException;
import com.smartca.exception.ConflictException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.repository.ClientFirmMappingRepository;
import com.smartca.repository.ClientProfileRepository;
import com.smartca.repository.TenantRepository;
import com.smartca.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientService {

    private final UserRepository userRepository;
    private final ClientProfileRepository clientProfileRepository;
    private final ClientFirmMappingRepository mappingRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Transactional
    public ClientResponse register(ClientRegisterRequest dto) {
        if (userRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            throw new ConflictException("User with this email already exists");
        }

        List<UUID> requestedFirmIds = dto.getFirmIds() == null ? List.of() : dto.getFirmIds();
        int maxFirms = appProperties.getBusiness().getMaxFirmsPerClient();
        if (requestedFirmIds.size() > maxFirms) {
            throw new BusinessRuleException("A client can link to at most " + maxFirms + " firms");
        }

        User user = User.builder()
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .role(Role.CLIENT)
                .active(true)
                .emailVerified(false)
                .failedLoginAttempts(0)
                .build();
        user = userRepository.save(user);

        ClientProfile profile = ClientProfile.builder()
                .user(user)
                .build();
        clientProfileRepository.save(profile);

        linkFirmsInternal(user, requestedFirmIds);

        auditLogService.record(AuditAction.CREATE, "Client", user.getId(),
                "Client registered: " + user.getEmail());

        log.info("Client registered: email={} firms={}", user.getEmail(), requestedFirmIds.size());
        return toResponse(user, profile);
    }

    @Transactional
    public ClientResponse linkFirms(UUID clientUserId, LinkFirmsRequest request) {
        User user = userRepository.findById(clientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientUserId));

        if (user.getRole() != Role.CLIENT) {
            throw new BusinessRuleException("User is not a client");
        }

        int maxFirms = appProperties.getBusiness().getMaxFirmsPerClient();
        long existing = mappingRepository.countByClientUserIdAndActiveTrue(clientUserId);
        if (existing + request.getFirmIds().size() > maxFirms) {
            throw new BusinessRuleException("A client can link to at most " + maxFirms + " firms");
        }

        linkFirmsInternal(user, request.getFirmIds());

        ClientProfile profile = clientProfileRepository.findByUserId(user.getId()).orElse(null);
        return toResponse(user, profile);
    }

    @Transactional
    public void unlinkFirm(UUID clientUserId, UUID tenantId) {
        ClientFirmMapping mapping = mappingRepository.findByClientUserIdAndTenantId(clientUserId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Client-Firm mapping not found"));
        mapping.setActive(false);
        mapping.setUnlinkedAt(Instant.now());

        auditLogService.record(AuditAction.DELETE, "ClientFirmMapping", mapping.getId(),
                "Client " + clientUserId + " unlinked from firm " + tenantId);
    }

    @Transactional(readOnly = true)
    public Page<ClientResponse> listClientsForFirm(UUID tenantId, Pageable pageable) {
        Page<ClientFirmMapping> mappings = mappingRepository.findByTenantIdAndActiveTrue(tenantId, pageable);
        return mappings.map(m -> {
            User u = m.getClientUser();
            ClientProfile profile = clientProfileRepository.findByUserId(u.getId()).orElse(null);
            return toResponse(u, profile);
        });
    }

    @Transactional(readOnly = true)
    public Page<ClientResponse> listAllClients(Pageable pageable) {
        Page<User> users = userRepository.findAllByRole(Role.CLIENT, pageable);
        return users.map(u -> {
            ClientProfile profile = clientProfileRepository.findByUserId(u.getId()).orElse(null);
            return toResponse(u, profile);
        });
    }

    @Transactional(readOnly = true)
    public ClientResponse getById(UUID clientUserId) {
        User user = userRepository.findById(clientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientUserId));
        if (user.getRole() != Role.CLIENT) {
            throw new ResourceNotFoundException("Client", clientUserId);
        }
        ClientProfile profile = clientProfileRepository.findByUserId(user.getId()).orElse(null);
        return toResponse(user, profile);
    }

    private void linkFirmsInternal(User client, List<UUID> firmIds) {
        Set<UUID> seen = new HashSet<>();
        for (UUID firmId : firmIds) {
            if (!seen.add(firmId)) continue;

            Tenant tenant = tenantRepository.findById(firmId)
                    .orElseThrow(() -> new ResourceNotFoundException("Firm", firmId));
            if (tenant.getStatus() != TenantStatus.APPROVED) {
                throw new BusinessRuleException("Only approved firms can be linked: " + tenant.getFirmName());
            }
            if (mappingRepository.existsByClientUserIdAndTenantIdAndActiveTrue(client.getId(), firmId)) {
                continue;
            }

            ClientFirmMapping mapping = ClientFirmMapping.builder()
                    .clientUser(client)
                    .tenant(tenant)
                    .active(true)
                    .linkedAt(Instant.now())
                    .build();
            mappingRepository.save(mapping);

            notifyFirmAdmins(tenant, client);
        }
    }

    private void notifyFirmAdmins(Tenant tenant, User client) {
        List<User> firmUsers = userRepository.findByTenantIdAndRole(tenant.getId(), Role.CA_ADMIN,
                Pageable.unpaged()).getContent();
        for (User fu : firmUsers) {
            notificationService.push(fu, tenant, NotificationType.GENERAL,
                    "New client linked",
                    "Client " + client.getFullName() + " has connected to your firm.",
                    client.getId(), null);
        }
    }

    private ClientResponse toResponse(User user, ClientProfile profile) {
        List<UUID> firmIds = mappingRepository.findByClientUserIdAndActiveTrue(user.getId())
                .stream().map(m -> m.getTenant().getId()).toList();

        return ClientResponse.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .active(user.getActive())
                .panNumber(profile != null ? profile.getPanNumber() : null)
                .gstNumber(profile != null ? profile.getGstNumber() : null)
                .businessName(profile != null ? profile.getBusinessName() : null)
                .businessType(profile != null ? profile.getBusinessType() : null)
                .city(profile != null ? profile.getCity() : null)
                .state(profile != null ? profile.getState() : null)
                .linkedFirmIds(firmIds)
                .createdAt(user.getCreatedAt())
                .build();
    }
}
