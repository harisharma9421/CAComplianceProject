package com.smartca.dto.response;

import com.smartca.enums.ServiceCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private ServiceCategory category;
    private Boolean active;
}
