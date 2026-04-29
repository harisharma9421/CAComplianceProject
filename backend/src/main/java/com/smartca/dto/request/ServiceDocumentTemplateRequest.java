package com.smartca.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceDocumentTemplateRequest {

    @NotBlank @Size(max = 60)
    private String code;

    @NotBlank @Size(max = 150)
    private String label;

    @Size(max = 500)
    private String description;

    @Size(max = 250)
    private String allowedTypes;

    @NotNull
    private Boolean required;

    private Integer displayOrder;
}
