package com.smartca.controller;

import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.DocumentResponse;
import com.smartca.security.SecurityUtils;
import com.smartca.service.DocumentPipelineService;
import com.smartca.service.DocumentPipelineService.ExtractedDataView;
import com.smartca.service.DocumentPipelineService.FilingStatusView;
import com.smartca.service.DocumentPipelineService.OcrStatusView;
import com.smartca.service.DocumentPipelineService.VerifyRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Endpoints for the document processing pipeline:
 *  - GET  /documents/{id}
 *  - GET  /documents/{id}/ocr-status
 *  - GET  /documents/{id}/extracted-data
 *  - POST /documents/{id}/verify
 *  - GET  /documents/{id}/filing-status
 */
@RestController
@RequestMapping("/documents")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class DocumentPipelineController {

    private final DocumentPipelineService pipelineService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentResponse>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(pipelineService.get(id)));
    }

    @GetMapping("/{id}/ocr-status")
    public ResponseEntity<ApiResponse<OcrStatusView>> ocrStatus(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(pipelineService.ocrStatus(id)));
    }

    @GetMapping("/{id}/extracted-data")
    public ResponseEntity<ApiResponse<ExtractedDataView>> extractedData(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(pipelineService.extractedData(id)));
    }

    @PostMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('CA_ADMIN','CA_STAFF','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<ExtractedDataView>> verify(
            @PathVariable UUID id,
            @RequestBody VerifyRequest body) {
        String verifier = SecurityUtils.currentPrincipal().getEmail();
        return ResponseEntity.ok(ApiResponse.ok(
                pipelineService.verify(id, body, verifier),
                "Document verified and auto-filing initiated"));
    }

    @GetMapping("/{id}/filing-status")
    public ResponseEntity<ApiResponse<FilingStatusView>> filingStatus(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(pipelineService.filingStatus(id)));
    }
}
