package com.smartca.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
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
public class LinkFirmsRequest {

    @NotEmpty
    @Size(max = 3, message = "A client can link to at most 3 firms")
    private List<UUID> firmIds;
}
