package com.smartca.controller;

import com.smartca.dto.request.FormFieldRequest;
import com.smartca.dto.request.ServiceFormTemplateRequest;
import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.FormFieldResponse;
import com.smartca.dto.response.ServiceFormTemplateResponse;
import com.smartca.service.ServiceFormTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/form-templates")
@RequiredArgsConstructor
@Tag(name = "Form Templates", description = "Service form template management")
public class ServiceFormTemplateController {

    private final ServiceFormTemplateService formTemplateService;

    /**
     * Get form template for a service (client-facing, read-only)
     */
    @GetMapping("/service/{serviceId}")
    @Operation(summary = "Get service form template", description = "Retrieve form template for a specific service")
    public ResponseEntity<ApiResponse<ServiceFormTemplateResponse>> getByService(
            @Parameter(description = "Service ID") @PathVariable UUID serviceId) {
        ServiceFormTemplateResponse response = formTemplateService.getByServiceId(serviceId);
        return ResponseEntity.ok(ApiResponse.ok(response, "Form template retrieved"));
    }

    /**
     * Get form template by ID (admin-facing)
     */
    @GetMapping("/{formTemplateId}")
    @Operation(summary = "Get form template by ID")
    public ResponseEntity<ApiResponse<ServiceFormTemplateResponse>> getById(
            @Parameter(description = "Form template ID") @PathVariable UUID formTemplateId) {
        ServiceFormTemplateResponse response = formTemplateService.getById(formTemplateId);
        return ResponseEntity.ok(ApiResponse.ok(response, "Form template retrieved"));
    }

    /**
     * Create or update form template for a service (admin only)
     */
    @PostMapping("/service/{serviceId}")
    @Operation(summary = "Create or update form template", description = "Firms can define custom forms for their services")
    public ResponseEntity<ApiResponse<ServiceFormTemplateResponse>> createOrUpdate(
            @Parameter(description = "Service ID") @PathVariable UUID serviceId,
            @RequestBody ServiceFormTemplateRequest request) {
        ServiceFormTemplateResponse response = formTemplateService.createOrUpdate(serviceId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Form template created/updated"));
    }

    /**
     * Add field to form template
     */
    @PostMapping("/{formTemplateId}/fields")
    @Operation(summary = "Add field to form", description = "Add a new field to the form template")
    public ResponseEntity<ApiResponse<FormFieldResponse>> addField(
            @Parameter(description = "Form template ID") @PathVariable UUID formTemplateId,
            @RequestBody FormFieldRequest request) {
        FormFieldResponse response = formTemplateService.addField(formTemplateId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Field added"));
    }

    /**
     * Update a form field
     */
    @PutMapping("/fields/{fieldId}")
    @Operation(summary = "Update form field")
    public ResponseEntity<ApiResponse<FormFieldResponse>> updateField(
            @Parameter(description = "Field ID") @PathVariable UUID fieldId,
            @RequestBody FormFieldRequest request) {
        FormFieldResponse response = formTemplateService.updateField(fieldId, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Field updated"));
    }

    /**
     * Delete a form field
     */
    @DeleteMapping("/fields/{fieldId}")
    @Operation(summary = "Delete form field")
    public ResponseEntity<ApiResponse<Void>> deleteField(
            @Parameter(description = "Field ID") @PathVariable UUID fieldId) {
        formTemplateService.deleteField(fieldId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Field deleted"));
    }

    /**
     * Delete entire form template
     */
    @DeleteMapping("/{formTemplateId}")
    @Operation(summary = "Delete form template")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(
            @Parameter(description = "Form template ID") @PathVariable UUID formTemplateId) {
        formTemplateService.deleteFormTemplate(formTemplateId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Form template deleted"));
    }
}
