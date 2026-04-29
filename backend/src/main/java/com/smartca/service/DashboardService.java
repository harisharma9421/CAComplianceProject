package com.smartca.service;

import com.smartca.dto.response.DashboardResponse;
import com.smartca.dto.response.SuperAdminDashboardResponse;
import com.smartca.enums.DocumentStatus;
import com.smartca.enums.FilingStatus;
import com.smartca.enums.RegistrationStatus;
import com.smartca.enums.Role;
import com.smartca.enums.TaskStatus;
import com.smartca.enums.TenantStatus;
import com.smartca.repository.ClientFirmMappingRepository;
import com.smartca.repository.ComplianceTaskRepository;
import com.smartca.repository.DocumentRepository;
import com.smartca.repository.FilingRepository;
import com.smartca.repository.FirmRegistrationRequestRepository;
import com.smartca.repository.FirmServiceMappingRepository;
import com.smartca.repository.ServiceMasterRepository;
import com.smartca.repository.TenantRepository;
import com.smartca.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final ComplianceTaskRepository taskRepository;
    private final FilingRepository filingRepository;
    private final ClientFirmMappingRepository mappingRepository;
    private final FirmServiceMappingRepository firmServiceMappingRepository;
    private final ServiceMasterRepository serviceMasterRepository;
    private final FirmRegistrationRequestRepository registrationRepository;

    @Transactional(readOnly = true)
    public DashboardResponse firmDashboard(UUID tenantId) {
        long clients = mappingRepository.countByTenantIdAndActiveTrue(tenantId);
        long documents = documentRepository.countByTenantId(tenantId);
        long tasks = taskRepository.countByTenantId(tenantId);
        long services = firmServiceMappingRepository.countByTenantIdAndOfferedTrue(tenantId);
        long filings = filingRepository.countByTenantId(tenantId);

        Map<String, Long> tasksByStatus = new LinkedHashMap<>();
        for (TaskStatus st : TaskStatus.values()) {
            tasksByStatus.put(st.name(), taskRepository.countByTenantIdAndStatus(tenantId, st));
        }

        Map<String, Long> documentsByStatus = new LinkedHashMap<>();
        for (DocumentStatus st : DocumentStatus.values()) {
            documentsByStatus.put(st.name(), documentRepository.countByTenantIdAndStatus(tenantId, st));
        }

        Map<String, Long> filingsByStatus = new LinkedHashMap<>();
        for (FilingStatus st : FilingStatus.values()) {
            filingsByStatus.put(st.name(), filingRepository.countByTenantIdAndStatus(tenantId, st));
        }

        long overdue = taskRepository.findByTenantIdAndDueDateBeforeAndStatusNot(
                tenantId, LocalDate.now(), TaskStatus.COMPLETED).size();

        long pendingDocs = documentsByStatus.getOrDefault(DocumentStatus.UPLOADED.name(), 0L)
                + documentsByStatus.getOrDefault(DocumentStatus.UNDER_REVIEW.name(), 0L);

        int progress = 0;
        if (tasks > 0) {
            long completed = tasksByStatus.getOrDefault(TaskStatus.COMPLETED.name(), 0L);
            progress = (int) Math.round((completed * 100.0) / tasks);
        }

        return DashboardResponse.builder()
                .totalClients(clients)
                .totalDocuments(documents)
                .totalTasks(tasks)
                .totalServices(services)
                .totalFilings(filings)
                .tasksByStatus(tasksByStatus)
                .documentsByStatus(documentsByStatus)
                .filingsByStatus(filingsByStatus)
                .overdueTasksCount(overdue)
                .pendingDocumentsCount(pendingDocs)
                .workProgressPercent(progress)
                .build();
    }

    @Transactional(readOnly = true)
    public SuperAdminDashboardResponse superAdminDashboard() {
        long totalFirms = tenantRepository.count();
        long approved = tenantRepository.countByStatus(TenantStatus.APPROVED);
        long pending = registrationRepository.countByStatus(RegistrationStatus.PENDING);
        long rejected = registrationRepository.countByStatus(RegistrationStatus.REJECTED);
        long clients = userRepository.findAllByRole(Role.CLIENT, org.springframework.data.domain.Pageable.unpaged())
                .getTotalElements();
        long documents = documentRepository.count();
        long tasks = taskRepository.count();
        long services = serviceMasterRepository.count();
        long users = userRepository.count();

        return SuperAdminDashboardResponse.builder()
                .totalFirms(totalFirms)
                .approvedFirms(approved)
                .pendingFirms(pending)
                .rejectedFirms(rejected)
                .totalClients(clients)
                .totalDocuments(documents)
                .totalTasks(tasks)
                .totalServices(services)
                .totalUsers(users)
                .build();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> clientDashboard(UUID clientUserId) {
        Map<String, Object> map = new HashMap<>();
        map.put("linkedFirms", mappingRepository.countByClientUserIdAndActiveTrue(clientUserId));
        map.put("documents", documentRepository.findByClientUserId(clientUserId,
                org.springframework.data.domain.Pageable.unpaged()).getTotalElements());
        map.put("tasks", taskRepository.findByClientUserId(clientUserId,
                org.springframework.data.domain.Pageable.unpaged()).getTotalElements());
        map.put("filings", filingRepository.findByClientUserId(clientUserId,
                org.springframework.data.domain.Pageable.unpaged()).getTotalElements());
        return map;
    }
}
