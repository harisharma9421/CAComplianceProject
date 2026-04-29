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
public class ServiceFormTemplateResponse {
    private UUID id;
    private UUID serviceId;
    private String title;
    private String description;
    private String instructions;
    private List<FormFieldResponse> fields;
    private Boolean active;
}
