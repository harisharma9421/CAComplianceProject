package com.smartca.service;

import com.smartca.dto.request.StaffCreateRequest;
import com.smartca.dto.response.UserResponse;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import com.smartca.enums.AuditAction;
import com.smartca.enums.Role;
import com.smartca.exception.ConflictException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.mapper.UserMapper;
import com.smartca.repository.TenantRepository;
import com.smartca.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final AuditLogService auditLogService;

    @Transactional
    public UserResponse createStaff(UUID tenantId, StaffCreateRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new ConflictException("A user with this email already exists");
        }
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));

        User user = User.builder()
                .fullName(req.getFullName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .role(Role.CA_STAFF)
                .tenant(tenant)
                .active(true)
                .emailVerified(true)
                .failedLoginAttempts(0)
                .build();
        user = userRepository.save(user);
        auditLogService.record(AuditAction.CREATE, "User", user.getId(),
                "Staff created: " + user.getEmail());
        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> listStaff(UUID tenantId, Pageable pageable) {
        return userRepository.findByTenantIdAndRole(tenantId, Role.CA_STAFF, pageable)
                .map(userMapper::toResponse);
    }

    @Transactional
    public void deactivate(UUID userId, UUID tenantId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (user.getTenant() == null || !user.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        user.setActive(false);
    }
}
