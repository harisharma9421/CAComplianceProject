package com.smartca.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FirmServiceSelectionRequest {

    @NotNull
    @Valid
    private List<FirmServiceItem> services;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FirmServiceItem {
        @NotNull
        private UUID serviceId;
        private BigDecimal basePrice;
        private String customNotes;
        @Builder.Default
        private Boolean offered = Boolean.TRUE;
    }
}
