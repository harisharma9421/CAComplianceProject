package com.smartca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceDocumentTemplateResponse {
    private UUID id;
    private String code;
    private String label;
    private String description;
    private String allowedTypes;
    private Boolean required;
    private Integer displayOrder;
}
