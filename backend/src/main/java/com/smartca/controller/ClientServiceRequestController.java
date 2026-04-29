package com.smartca.controller;

import com.smartca.dto.request.CreateServiceRequestDto;
import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.ChecklistItemResponse;
import com.smartca.dto.response.ClientServiceRequestResponse;
import com.smartca.dto.response.PageResponse;
import com.smartca.enums.ServiceRequestStatus;
import com.smartca.exception.ForbiddenException;
import com.smartca.security.SecurityUtils;
import com.smartca.service.ClientServiceRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Service-driven document workflow. Endpoints:
 *   POST   /requests                       create (or resume) a DRAFT request
 *   GET    /requests/mine                  list the caller's requests
 *   GET    /requests/firm                  list requests targeted at caller's firm
 *   GET    /requests/{id}                  full request + checklist
 *   GET    /requests/{id}/checklist        just the checklist array
 *   POST   /requests/{id}/upload?templateId=UUID    upload file for one slot
 *   POST   /requests/{id}/submit           transition DRAFT → SUBMITTED
 */
@RestController
@RequestMapping("/requests")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class ClientServiceRequestController {

    private final ClientServiceRequestService service;

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<ClientServiceRequestResponse>> create(
            @Valid @RequestBody CreateServiceRequestDto body) {
        UUID clientId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(ApiResponse.ok(service.create(clientId, body), "Request ready"));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<PageResponse<ClientServiceRequestResponse>>> mine(
            Pageable pageable) {
        UUID clientId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(service.listForClient(clientId, pageable))));
    }

    @GetMapping("/firm")
    @PreAuthorize("hasAnyRole('CA_ADMIN','CA_STAFF','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<ClientServiceRequestResponse>>> firm(
            @RequestParam(required = false) ServiceRequestStatus status,
            Pageable pageable) {
        UUID tenantId = SecurityUtils.currentTenantId();
        if (tenantId == null && !SecurityUtils.isSuperAdmin()) {
            throw new ForbiddenException("No tenant on current user");
        }
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(service.listForFirm(tenantId, status, pageable))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClientServiceRequestResponse>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(service.get(id)));
    }

    @GetMapping("/{id}/checklist")
    public ResponseEntity<ApiResponse<List<ChecklistItemResponse>>> checklist(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(service.checklist(id)));
    }

    @PostMapping(path = "/{id}/upload", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<ChecklistItemResponse>> upload(
            @PathVariable UUID id,
            @RequestParam UUID templateId,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok(service.upload(id, templateId, file),
                "Document uploaded"));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<ClientServiceRequestResponse>> submit(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(service.submit(id), "Request submitted"));
    }
}
