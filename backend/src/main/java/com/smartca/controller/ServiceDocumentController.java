package com.smartca.controller;

import com.smartca.dto.request.ServiceDocumentTemplateRequest;
import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.ServiceDocumentTemplateResponse;
import com.smartca.service.ServiceDocumentTemplateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/services")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class ServiceDocumentController {

    private final ServiceDocumentTemplateService templateService;

    /** Required/optional document list the chosen service demands. */
    @GetMapping("/{serviceId}/documents")
    public ResponseEntity<ApiResponse<List<ServiceDocumentTemplateResponse>>> list(
            @PathVariable UUID serviceId) {
        return ResponseEntity.ok(ApiResponse.ok(templateService.listForService(serviceId)));
    }

    @PostMapping("/{serviceId}/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CA_ADMIN')")
    public ResponseEntity<ApiResponse<ServiceDocumentTemplateResponse>> create(
            @PathVariable UUID serviceId,
            @Valid @RequestBody ServiceDocumentTemplateRequest body) {
        return ResponseEntity.ok(ApiResponse.ok(templateService.create(serviceId, body),
                "Template added"));
    }

    @DeleteMapping("/{serviceId}/documents/{templateId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CA_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID serviceId,
            @PathVariable UUID templateId) {
        templateService.delete(templateId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Template removed"));
    }
}
