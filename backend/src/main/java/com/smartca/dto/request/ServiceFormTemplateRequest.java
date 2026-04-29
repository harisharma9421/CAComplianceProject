package com.smartca.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceFormTemplateRequest {
    private String title;
    private String description;
    private String instructions;
    private Boolean active;
}
