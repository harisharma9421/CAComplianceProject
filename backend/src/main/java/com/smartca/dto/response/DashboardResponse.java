package com.smartca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private long totalClients;
    private long totalDocuments;
    private long totalTasks;
    private long totalServices;
    private long totalFilings;
    private Map<String, Long> tasksByStatus;
    private Map<String, Long> documentsByStatus;
    private Map<String, Long> filingsByStatus;
    private long overdueTasksCount;
    private long pendingDocumentsCount;
    private Integer workProgressPercent;
}
