package com.smartca.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OcrFormTemplateRequest {
    private String code;
    private String name;
    private String description;
    private UUID serviceId;
    private String filingType;
    private String documentType;
    private Boolean active;
}
