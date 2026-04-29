package com.smartca.controller;

import com.smartca.dto.request.ClientRegisterRequest;
import com.smartca.dto.request.DocumentUploadRequest;
import com.smartca.dto.request.LinkFirmsRequest;
import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.ClientResponse;
import com.smartca.dto.response.DocumentResponse;
import com.smartca.dto.response.FilingResponse;
import com.smartca.dto.response.FirmServiceResponse;
import com.smartca.dto.response.PageResponse;
import com.smartca.dto.response.TaskResponse;
import com.smartca.security.SecurityUtils;
import com.smartca.service.ClientService;
import com.smartca.service.DashboardService;
import com.smartca.service.DocumentService;
import com.smartca.service.FilingService;
import com.smartca.service.ServiceManagementService;
import com.smartca.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/client")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final DocumentService documentService;
    private final TaskService taskService;
    private final FilingService filingService;
    private final ServiceManagementService serviceManagementService;
    private final DashboardService dashboardService;

    @PostMapping(value = "/register")
    public ResponseEntity<ApiResponse<ClientResponse>> register(
            @Valid @RequestBody ClientRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(clientService.register(request), "Client registered"));
    }

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<ClientResponse>> me() {
        return ResponseEntity.ok(ApiResponse.ok(
                clientService.getById(SecurityUtils.currentUserId())));
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/firms/link")
    public ResponseEntity<ApiResponse<ClientResponse>> linkFirms(@Valid @RequestBody LinkFirmsRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                clientService.linkFirms(SecurityUtils.currentUserId(), request),
                "Firms linked"));
    }

    @PreAuthorize("hasRole('CLIENT')")
    @DeleteMapping("/firms/{firmId}")
    public ResponseEntity<ApiResponse<Void>> unlinkFirm(@PathVariable UUID firmId) {
        clientService.unlinkFirm(SecurityUtils.currentUserId(), firmId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Firm unlinked"));
    }

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/firms/{firmId}/services")
    public ResponseEntity<ApiResponse<List<FirmServiceResponse>>> firmServices(@PathVariable UUID firmId) {
        return ResponseEntity.ok(ApiResponse.ok(serviceManagementService.listOfferedByFirm(firmId)));
    }

    // ========== DOCUMENTS ==========

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadDocument(
            @RequestPart("metadata") @Valid DocumentUploadRequest metadata,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                documentService.upload(SecurityUtils.currentUserId(), metadata, file),
                "Document uploaded"));
    }

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/documents")
    public ResponseEntity<ApiResponse<PageResponse<DocumentResponse>>> myDocuments(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(documentService.listForClient(SecurityUtils.currentUserId(), pageable))));
    }

    // ========== TASKS ==========

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/tasks")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> myTasks(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(taskService.listForClient(SecurityUtils.currentUserId(), pageable))));
    }

    // ========== FILINGS ==========

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/filings")
    public ResponseEntity<ApiResponse<PageResponse<FilingResponse>>> myFilings(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(filingService.listForClient(SecurityUtils.currentUserId(), pageable))));
    }

    // ========== DASHBOARD ==========

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(
                dashboardService.clientDashboard(SecurityUtils.currentUserId())));
    }
}
