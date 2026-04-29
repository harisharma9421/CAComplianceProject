package com.smartca.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OcrFieldRequest {
    private String fieldKey;
    private String label;
    private String description;
    private String dataType;  // STRING, NUMBER, DATE, EMAIL, PHONE, CURRENCY
    private String validationPattern;
    private String validationMessage;
    private Boolean required;
    private Integer displayOrder;
    private String helpText;
    private Boolean active;
}
