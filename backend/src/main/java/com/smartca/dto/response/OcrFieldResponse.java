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
public class OcrFieldResponse {
    private UUID id;
    private String fieldKey;
    private String label;
    private String description;
    private String dataType;
    private String validationPattern;
    private String validationMessage;
    private Boolean required;
    private Integer displayOrder;
    private String helpText;
    private Boolean active;
}
