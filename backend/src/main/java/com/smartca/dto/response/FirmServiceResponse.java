package com.smartca.dto.response;

import com.smartca.enums.ServiceCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FirmServiceResponse {
    private UUID mappingId;
    private UUID serviceId;
    private String code;
    private String name;
    private String description;
    private ServiceCategory category;
    private BigDecimal basePrice;
    private String customNotes;
    private Boolean offered;
}
