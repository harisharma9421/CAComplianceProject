package com.smartca.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateServiceRequestDto {

    @NotNull
    private UUID tenantId;

    @NotNull
    private UUID serviceId;

    @Size(max = 1000)
    private String notes;
}
