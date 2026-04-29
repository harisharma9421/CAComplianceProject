package com.smartca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OcrFormTemplateResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private UUID serviceId;
    private String filingType;
    private String documentType;
    private List<OcrFieldResponse> fields;
    private Boolean active;
}
