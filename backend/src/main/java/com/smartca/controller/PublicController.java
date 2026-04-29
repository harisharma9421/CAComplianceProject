package com.smartca.controller;

import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.ServiceResponse;
import com.smartca.dto.response.TenantResponse;
import com.smartca.service.ServiceManagementService;
import com.smartca.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicController {

    private final TenantService tenantService;
    private final ServiceManagementService serviceManagementService;

    @GetMapping("/firms")
    public ResponseEntity<ApiResponse<List<TenantResponse>>> approvedFirms() {
        return ResponseEntity.ok(ApiResponse.ok(tenantService.listApproved()));
    }

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<List<ServiceResponse>>> services() {
        return ResponseEntity.ok(ApiResponse.ok(serviceManagementService.listMasters()));
    }
}
