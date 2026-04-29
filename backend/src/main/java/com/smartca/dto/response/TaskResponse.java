package com.smartca.dto.response;

import com.smartca.enums.Priority;
import com.smartca.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private UUID id;
    private UUID tenantId;
    private UUID clientUserId;
    private String clientName;
    private UUID serviceId;
    private String serviceName;
    private String title;
    private String description;
    private TaskStatus status;
    private Priority priority;
    private LocalDate dueDate;
    private Integer progressPercent;
    private String completionNotes;
    private List<AssigneeSummary> assignees;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssigneeSummary {
        private UUID userId;
        private String fullName;
        private String email;
    }
}
