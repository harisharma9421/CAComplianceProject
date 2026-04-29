package com.smartca.dto.request;

import com.smartca.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskCreateRequest {

    @NotNull
    private UUID clientUserId;

    private UUID serviceId;

    @NotBlank
    @Size(max = 250)
    private String title;

    @Size(max = 2000)
    private String description;

    @NotNull
    private Priority priority;

    private LocalDate dueDate;

    private List<UUID> assigneeUserIds;
}
