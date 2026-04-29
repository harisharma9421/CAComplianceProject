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
public class FormFieldResponse {
    private UUID id;
    private String fieldKey;
    private String label;
    private String placeholder;
    private String description;
    private String fieldType;
    private String validationPattern;
    private String validationMessage;
    private String options;
    private Boolean required;
    private Integer displayOrder;
    private String visibilityCondition;
    private Boolean active;
}
