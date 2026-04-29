package com.smartca.controller;

import com.smartca.dto.request.OcrFieldRequest;
import com.smartca.dto.request.OcrFormTemplateRequest;
import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.OcrFieldResponse;
import com.smartca.dto.response.OcrFormTemplateResponse;
import com.smartca.service.OcrFormTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ocr-form-templates")
@RequiredArgsConstructor
@Tag(name = "OCR Form Templates", description = "OCR form template management for documents")
public class OcrFormTemplateController {

    private final OcrFormTemplateService ocrFormTemplateService;

    /**
     * Get OCR template by code (client-facing)
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "Get OCR template by code", description = "Retrieve OCR form configuration by unique code")
    public ResponseEntity<ApiResponse<OcrFormTemplateResponse>> getByCode(
            @Parameter(description = "OCR template code") @PathVariable String code) {
        OcrFormTemplateResponse response = ocrFormTemplateService.getByCode(code);
        return ResponseEntity.ok(ApiResponse.ok(response, "OCR template retrieved"));
    }

    /**
     * Get OCR template by ID
     */
    @GetMapping("/{templateId}")
    @Operation(summary = "Get OCR template by ID")
    public ResponseEntity<ApiResponse<OcrFormTemplateResponse>> getById(
            @Parameter(description = "Template ID") @PathVariable UUID templateId) {
        OcrFormTemplateResponse response = ocrFormTemplateService.getById(templateId);
        return ResponseEntity.ok(ApiResponse.ok(response, "OCR template retrieved"));
    }

    /**
     * Get OCR templates by filing type
     */
    @GetMapping("/filing/{filingType}")
    @Operation(summary = "Get OCR templates by filing type", 
            description = "Retrieve all OCR templates applicable to a filing type")
    public ResponseEntity<ApiResponse<List<OcrFormTemplateResponse>>> getByFilingType(
            @Parameter(description = "Filing type") @PathVariable String filingType) {
        List<OcrFormTemplateResponse> response = ocrFormTemplateService.getByFilingType(filingType);
        return ResponseEntity.ok(ApiResponse.ok(response, "OCR templates retrieved"));
    }

    /**
     * Get OCR templates by service
     */
    @GetMapping("/service/{serviceId}")
    @Operation(summary = "Get OCR templates by service")
    public ResponseEntity<ApiResponse<List<OcrFormTemplateResponse>>> getByService(
            @Parameter(description = "Service ID") @PathVariable UUID serviceId) {
        List<OcrFormTemplateResponse> response = ocrFormTemplateService.getByServiceId(serviceId);
        return ResponseEntity.ok(ApiResponse.ok(response, "OCR templates retrieved"));
    }

    /**
     * Get OCR templates by document type
     */
    @GetMapping("/document-type/{documentType}")
    @Operation(summary = "Get OCR templates by document type")
    public ResponseEntity<ApiResponse<List<OcrFormTemplateResponse>>> getByDocumentType(
            @Parameter(description = "Document type") @PathVariable String documentType) {
        List<OcrFormTemplateResponse> response = ocrFormTemplateService.getByDocumentType(documentType);
        return ResponseEntity.ok(ApiResponse.ok(response, "OCR templates retrieved"));
    }

    /**
     * Create OCR template (super-admin only)
     */
    @PostMapping
    @Operation(summary = "Create OCR template", description = "Create a new OCR form configuration")
    public ResponseEntity<ApiResponse<OcrFormTemplateResponse>> create(
            @RequestBody OcrFormTemplateRequest request) {
        OcrFormTemplateResponse response = ocrFormTemplateService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "OCR template created"));
    }

    /**
     * Update OCR template
     */
    @PutMapping("/{templateId}")
    @Operation(summary = "Update OCR template")
    public ResponseEntity<ApiResponse<OcrFormTemplateResponse>> update(
            @Parameter(description = "Template ID") @PathVariable UUID templateId,
            @RequestBody OcrFormTemplateRequest request) {
        OcrFormTemplateResponse response = ocrFormTemplateService.update(templateId, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "OCR template updated"));
    }

    /**
     * Add field to OCR template
     */
    @PostMapping("/{templateId}/fields")
    @Operation(summary = "Add field to OCR template", description = "Add a field to be extracted via OCR")
    public ResponseEntity<ApiResponse<OcrFieldResponse>> addField(
            @Parameter(description = "Template ID") @PathVariable UUID templateId,
            @RequestBody OcrFieldRequest request) {
        OcrFieldResponse response = ocrFormTemplateService.addField(templateId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "OCR field added"));
    }

    /**
     * Update OCR field
     */
    @PutMapping("/fields/{fieldId}")
    @Operation(summary = "Update OCR field")
    public ResponseEntity<ApiResponse<OcrFieldResponse>> updateField(
            @Parameter(description = "Field ID") @PathVariable UUID fieldId,
            @RequestBody OcrFieldRequest request) {
        OcrFieldResponse response = ocrFormTemplateService.updateField(fieldId, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "OCR field updated"));
    }

    /**
     * Delete OCR field
     */
    @DeleteMapping("/fields/{fieldId}")
    @Operation(summary = "Delete OCR field")
    public ResponseEntity<ApiResponse<Void>> deleteField(
            @Parameter(description = "Field ID") @PathVariable UUID fieldId) {
        ocrFormTemplateService.deleteField(fieldId);
        return ResponseEntity.ok(ApiResponse.ok(null, "OCR field deleted"));
    }

    /**
     * Delete OCR template
     */
    @DeleteMapping("/{templateId}")
    @Operation(summary = "Delete OCR template")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(
            @Parameter(description = "Template ID") @PathVariable UUID templateId) {
        ocrFormTemplateService.deleteTemplate(templateId);
        return ResponseEntity.ok(ApiResponse.ok(null, "OCR template deleted"));
    }
}
