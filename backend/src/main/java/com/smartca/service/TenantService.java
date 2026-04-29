package com.smartca.service;

import com.smartca.dto.response.TenantResponse;
import com.smartca.entity.Tenant;
import com.smartca.enums.TenantStatus;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.mapper.TenantMapper;
import com.smartca.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;
    private final TenantMapper tenantMapper;

    @Transactional(readOnly = true)
    public Page<TenantResponse> list(TenantStatus status, Pageable pageable) {
        Page<Tenant> page = (status != null)
                ? tenantRepository.findByStatus(status, pageable)
                : tenantRepository.findAll(pageable);
        return page.map(tenantMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<TenantResponse> listApproved() {
        return tenantRepository.findAllByStatus(TenantStatus.APPROVED)
                .stream()
                .map(tenantMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TenantResponse get(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .map(tenantMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));
    }

    @Transactional
    public TenantResponse suspend(UUID tenantId) {
        Tenant t = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));
        t.setStatus(TenantStatus.SUSPENDED);
        return tenantMapper.toResponse(t);
    }

    @Transactional
    public TenantResponse reactivate(UUID tenantId) {
        Tenant t = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));
        t.setStatus(TenantStatus.APPROVED);
        return tenantMapper.toResponse(t);
    }

    @Transactional(readOnly = true)
    public Tenant getEntity(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));
    }
}
