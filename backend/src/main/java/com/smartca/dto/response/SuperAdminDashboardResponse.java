package com.smartca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdminDashboardResponse {
    private long totalFirms;
    private long approvedFirms;
    private long pendingFirms;
    private long rejectedFirms;
    private long totalClients;
    private long totalDocuments;
    private long totalTasks;
    private long totalServices;
    private long totalUsers;
}
