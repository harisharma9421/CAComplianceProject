package com.smartca.controller;

import com.smartca.dto.request.FirmApprovalRequest;
import com.smartca.dto.request.ServiceCreateRequest;
import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.ClientResponse;
import com.smartca.dto.response.DocumentResponse;
import com.smartca.dto.response.FirmRegistrationResponse;
import com.smartca.dto.response.PageResponse;
import com.smartca.dto.response.ServiceResponse;
import com.smartca.dto.response.SuperAdminDashboardResponse;
import com.smartca.dto.response.TenantResponse;
import com.smartca.enums.RegistrationStatus;
import com.smartca.enums.TenantStatus;
import com.smartca.service.ClientService;
import com.smartca.service.DashboardService;
import com.smartca.service.DocumentService;
import com.smartca.service.FirmRegistrationService;
import com.smartca.service.ServiceManagementService;
import com.smartca.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/super-admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
public class SuperAdminController {

    private final FirmRegistrationService firmRegistrationService;
    private final TenantService tenantService;
    private final ClientService clientService;
    private final DocumentService documentService;
    private final ServiceManagementService serviceManagementService;
    private final DashboardService dashboardService;

    // ========== FIRM REGISTRATION REQUESTS ==========

    @GetMapping("/firm-registrations")
    public ResponseEntity<ApiResponse<PageResponse<FirmRegistrationResponse>>> listRegistrations(
            @RequestParam(required = false) RegistrationStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(firmRegistrationService.list(status, pageable))));
    }

    @GetMapping("/firm-registrations/{id}")
    public ResponseEntity<ApiResponse<FirmRegistrationResponse>> getRegistration(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(firmRegistrationService.get(id)));
    }

    @PostMapping("/firm-registrations/{id}/approve")
    public ResponseEntity<ApiResponse<FirmRegistrationResponse>> approve(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                firmRegistrationService.approve(id), "Firm approved"));
    }

    @PostMapping("/firm-registrations/{id}/reject")
    public ResponseEntity<ApiResponse<FirmRegistrationResponse>> reject(
            @PathVariable UUID id,
            @Valid @RequestBody FirmApprovalRequest body) {
        return ResponseEntity.ok(ApiResponse.ok(
                firmRegistrationService.reject(id, body), "Firm rejected"));
    }

    // ========== TENANTS ==========

    @GetMapping("/firms")
    public ResponseEntity<ApiResponse<PageResponse<TenantResponse>>> listFirms(
            @RequestParam(required = false) TenantStatus status, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(tenantService.list(status, pageable))));
    }

    @GetMapping("/firms/{id}")
    public ResponseEntity<ApiResponse<TenantResponse>> getFirm(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(tenantService.get(id)));
    }

    @PostMapping("/firms/{id}/suspend")
    public ResponseEntity<ApiResponse<TenantResponse>> suspend(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(tenantService.suspend(id), "Firm suspended"));
    }

    @PostMapping("/firms/{id}/reactivate")
    public ResponseEntity<ApiResponse<TenantResponse>> reactivate(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(tenantService.reactivate(id), "Firm reactivated"));
    }

    // ========== CLIENTS ==========

    @GetMapping("/clients")
    public ResponseEntity<ApiResponse<PageResponse<ClientResponse>>> listClients(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(clientService.listAllClients(pageable))));
    }

    // ========== DOCUMENTS ==========

    @GetMapping("/documents")
    public ResponseEntity<ApiResponse<PageResponse<DocumentResponse>>> listDocuments(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(documentService.listAll(pageable))));
    }

    // ========== SERVICE MASTER ==========

    @PostMapping("/services")
    public ResponseEntity<ApiResponse<ServiceResponse>> createService(
            @Valid @RequestBody ServiceCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                serviceManagementService.createMaster(request), "Service created"));
    }

    @PutMapping("/services/{id}/toggle")
    public ResponseEntity<ApiResponse<ServiceResponse>> toggleService(
            @PathVariable UUID id, @RequestParam boolean active) {
        return ResponseEntity.ok(ApiResponse.ok(
                serviceManagementService.toggleActive(id, active)));
    }

    // ========== DASHBOARD ==========

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<SuperAdminDashboardResponse>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.superAdminDashboard()));
    }
}
