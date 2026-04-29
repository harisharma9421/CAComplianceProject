package com.smartca.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormFieldRequest {
    private String fieldKey;
    private String label;
    private String placeholder;
    private String description;
    private String fieldType;  // TEXT, NUMBER, EMAIL, DATE, TEXTAREA, SELECT, CHECKBOX, RADIO, CURRENCY
    private String validationPattern;
    private String validationMessage;
    private String options;  // JSON for SELECT, RADIO, CHECKBOX
    private Boolean required;
    private Integer displayOrder;
    private String visibilityCondition;
    private Boolean active;
}
