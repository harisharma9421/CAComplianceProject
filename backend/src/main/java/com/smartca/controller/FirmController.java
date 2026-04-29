package com.smartca.controller;

import com.smartca.dto.request.FirmServiceSelectionRequest;
import com.smartca.dto.request.StaffCreateRequest;
import com.smartca.dto.request.TaskCreateRequest;
import com.smartca.dto.request.TaskUpdateRequest;
import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.ClientResponse;
import com.smartca.dto.response.DashboardResponse;
import com.smartca.dto.response.DocumentResponse;
import com.smartca.dto.response.FilingResponse;
import com.smartca.dto.response.FirmServiceResponse;
import com.smartca.dto.response.PageResponse;
import com.smartca.dto.response.TaskResponse;
import com.smartca.dto.response.UserResponse;
import com.smartca.enums.DocumentStatus;
import com.smartca.enums.TaskStatus;
import com.smartca.exception.ForbiddenException;
import com.smartca.security.SecurityUtils;
import com.smartca.service.ClientService;
import com.smartca.service.DashboardService;
import com.smartca.service.DocumentService;
import com.smartca.service.FilingService;
import com.smartca.service.ServiceManagementService;
import com.smartca.service.StaffService;
import com.smartca.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/firms")
@PreAuthorize("hasAnyRole('CA_ADMIN','CA_STAFF','SUPER_ADMIN')")
@RequiredArgsConstructor
public class FirmController {

    private final ServiceManagementService serviceManagementService;
    private final ClientService clientService;
    private final DocumentService documentService;
    private final TaskService taskService;
    private final FilingService filingService;
    private final StaffService staffService;
    private final DashboardService dashboardService;

    // ========== SERVICES ==========

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<List<FirmServiceResponse>>> myServices() {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(serviceManagementService.listForFirm(tenantId)));
    }

    @PutMapping("/services")
    @PreAuthorize("hasRole('CA_ADMIN')")
    public ResponseEntity<ApiResponse<List<FirmServiceResponse>>> selectServices(
            @Valid @RequestBody FirmServiceSelectionRequest request) {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(
                serviceManagementService.selectForFirm(tenantId, request),
                "Services updated"));
    }

    @DeleteMapping("/services/{serviceId}")
    @PreAuthorize("hasRole('CA_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> removeService(@PathVariable UUID serviceId) {
        UUID tenantId = currentTenantId();
        serviceManagementService.removeFromFirm(tenantId, serviceId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Service removed"));
    }

    // ========== CLIENTS ==========

    @GetMapping("/clients")
    public ResponseEntity<ApiResponse<PageResponse<ClientResponse>>> listClients(Pageable pageable) {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(clientService.listClientsForFirm(tenantId, pageable))));
    }

    @GetMapping("/clients/{clientId}")
    public ResponseEntity<ApiResponse<ClientResponse>> getClient(@PathVariable UUID clientId) {
        return ResponseEntity.ok(ApiResponse.ok(clientService.getById(clientId)));
    }

    // ========== DOCUMENTS ==========

    @GetMapping("/documents")
    public ResponseEntity<ApiResponse<PageResponse<DocumentResponse>>> listDocuments(Pageable pageable) {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(documentService.listForFirm(tenantId, pageable))));
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<ApiResponse<DocumentResponse>> getDocument(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(documentService.getOne(id)));
    }

    @PatchMapping("/documents/{id}/status")
    public ResponseEntity<ApiResponse<DocumentResponse>> updateDocStatus(
            @PathVariable UUID id,
            @RequestParam DocumentStatus status,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.ok(documentService.updateStatus(id, status, notes)));
    }

    // ========== TASKS ==========

    @PostMapping("/tasks")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(@Valid @RequestBody TaskCreateRequest request) {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(taskService.createForFirm(tenantId, request), "Task created"));
    }

    @GetMapping("/tasks")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> listTasks(
            @RequestParam(required = false) TaskStatus status, Pageable pageable) {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(taskService.listForFirm(tenantId, status, pageable))));
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getTask(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.get(id)));
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable UUID id, @Valid @RequestBody TaskUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.update(id, request)));
    }

    @PostMapping("/tasks/{id}/assign")
    public ResponseEntity<ApiResponse<TaskResponse>> assign(
            @PathVariable UUID id, @RequestParam UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.assignUser(id, userId), "User assigned"));
    }

    // ========== FILINGS ==========

    @PostMapping("/filings")
    public ResponseEntity<ApiResponse<FilingResponse>> createFiling(@RequestBody Map<String, Object> body) {
        UUID tenantId = currentTenantId();
        UUID clientUserId = UUID.fromString((String) body.get("clientUserId"));
        UUID serviceId = body.get("serviceId") != null ? UUID.fromString((String) body.get("serviceId")) : null;
        String filingType = (String) body.get("filingType");
        String period = (String) body.get("period");
        String financialYear = (String) body.get("financialYear");
        String remarks = (String) body.get("remarks");
        java.time.LocalDate dueDate = body.get("dueDate") != null
                ? java.time.LocalDate.parse((String) body.get("dueDate")) : null;
        return ResponseEntity.ok(ApiResponse.ok(
                filingService.create(tenantId, clientUserId, serviceId, filingType, period, financialYear, dueDate, remarks),
                "Filing created"));
    }

    @PostMapping("/filings/{id}/submit")
    public ResponseEntity<ApiResponse<FilingResponse>> submitFiling(
            @PathVariable UUID id, @RequestParam String acknowledgementNumber) {
        return ResponseEntity.ok(ApiResponse.ok(
                filingService.submit(id, acknowledgementNumber), "Filing submitted"));
    }

    @GetMapping("/filings")
    public ResponseEntity<ApiResponse<PageResponse<FilingResponse>>> listFilings(Pageable pageable) {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(filingService.listForFirm(tenantId, pageable))));
    }

    // ========== STAFF ==========

    @PostMapping("/staff")
    @PreAuthorize("hasRole('CA_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> createStaff(@Valid @RequestBody StaffCreateRequest request) {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(
                staffService.createStaff(tenantId, request), "Staff created"));
    }

    @GetMapping("/staff")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> listStaff(Pageable pageable) {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(staffService.listStaff(tenantId, pageable))));
    }

    @DeleteMapping("/staff/{id}")
    @PreAuthorize("hasRole('CA_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivateStaff(@PathVariable UUID id) {
        UUID tenantId = currentTenantId();
        staffService.deactivate(id, tenantId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Staff deactivated"));
    }

    // ========== DASHBOARD ==========

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponse>> dashboard() {
        UUID tenantId = currentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.firmDashboard(tenantId)));
    }

    private UUID currentTenantId() {
        UUID tenantId = SecurityUtils.currentTenantId();
        if (tenantId == null) {
            throw new ForbiddenException("No tenant associated with current user");
        }
        return tenantId;
    }
}
