package com.smartca.controller;

import com.smartca.dto.request.FirmRegistrationRequestDto;
import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.FirmRegistrationResponse;
import com.smartca.service.FirmRegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/firm-registration")
@RequiredArgsConstructor
public class FirmRegistrationController {

    private final FirmRegistrationService service;

    @PostMapping
    public ResponseEntity<ApiResponse<FirmRegistrationResponse>> submit(
            @Valid @RequestBody FirmRegistrationRequestDto request) {
        FirmRegistrationResponse res = service.submit(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(res, "Firm registration submitted. Awaiting super admin approval."));
    }
}
