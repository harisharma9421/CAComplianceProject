package com.smartca.service;

import com.smartca.dto.request.TaskCreateRequest;
import com.smartca.dto.request.TaskUpdateRequest;
import com.smartca.dto.response.TaskResponse;
import com.smartca.entity.ComplianceTask;
import com.smartca.entity.ServiceMaster;
import com.smartca.entity.Tenant;
import com.smartca.entity.TaskAssignment;
import com.smartca.entity.User;
import com.smartca.enums.AuditAction;
import com.smartca.enums.NotificationType;
import com.smartca.enums.Role;
import com.smartca.enums.TaskStatus;
import com.smartca.exception.BusinessRuleException;
import com.smartca.exception.ForbiddenException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.mapper.TaskMapper;
import com.smartca.repository.ClientFirmMappingRepository;
import com.smartca.repository.ComplianceTaskRepository;
import com.smartca.repository.ServiceMasterRepository;
import com.smartca.repository.TaskAssignmentRepository;
import com.smartca.repository.TenantRepository;
import com.smartca.repository.UserRepository;
import com.smartca.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final ComplianceTaskRepository taskRepository;
    private final TaskAssignmentRepository assignmentRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final ServiceMasterRepository serviceRepository;
    private final ClientFirmMappingRepository mappingRepository;
    private final TaskMapper taskMapper;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;
    private final ServiceManagementService serviceManagementService;

    @Transactional
    public TaskResponse createForFirm(UUID tenantId, TaskCreateRequest req) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));

        User client = userRepository.findById(req.getClientUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", req.getClientUserId()));

        if (!mappingRepository.existsByClientUserIdAndTenantIdAndActiveTrue(client.getId(), tenant.getId())) {
            throw new BusinessRuleException("Client is not linked to this firm");
        }

        ServiceMaster service = null;
        if (req.getServiceId() != null) {
            service = serviceRepository.findById(req.getServiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service", req.getServiceId()));
            serviceManagementService.validateFirmOffersService(tenantId, service.getId());
        }

        ComplianceTask task = ComplianceTask.builder()
                .tenant(tenant)
                .clientUser(client)
                .service(service)
                .title(req.getTitle())
                .description(req.getDescription())
                .status(TaskStatus.PENDING)
                .priority(req.getPriority())
                .dueDate(req.getDueDate())
                .progressPercent(0)
                .createdBy(SecurityUtils.currentUserId())
                .build();
        task = taskRepository.save(task);

        if (req.getAssigneeUserIds() != null) {
            for (UUID userId : req.getAssigneeUserIds()) {
                assign(task, userId);
            }
        }

        auditLogService.record(AuditAction.CREATE, "ComplianceTask", task.getId(),
                "Task created: " + task.getTitle());

        return buildResponse(task);
    }

    @Transactional
    public TaskResponse update(UUID taskId, TaskUpdateRequest req) {
        ComplianceTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
        assertFirmOwns(task);

        if (req.getTitle() != null) task.setTitle(req.getTitle());
        if (req.getDescription() != null) task.setDescription(req.getDescription());
        if (req.getStatus() != null) task.setStatus(req.getStatus());
        if (req.getPriority() != null) task.setPriority(req.getPriority());
        if (req.getDueDate() != null) task.setDueDate(req.getDueDate());
        if (req.getProgressPercent() != null) task.setProgressPercent(req.getProgressPercent());
        if (req.getCompletionNotes() != null) task.setCompletionNotes(req.getCompletionNotes());

        if (req.getStatus() == TaskStatus.COMPLETED) {
            task.setProgressPercent(100);
        }

        auditLogService.record(AuditAction.UPDATE, "ComplianceTask", task.getId(),
                "Task updated: status=" + task.getStatus());
        return buildResponse(task);
    }

    @Transactional
    public TaskResponse assignUser(UUID taskId, UUID userId) {
        ComplianceTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
        assertFirmOwns(task);
        assign(task, userId);
        return buildResponse(task);
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> listForFirm(UUID tenantId, TaskStatus status, Pageable pageable) {
        Page<ComplianceTask> page = (status != null)
                ? taskRepository.findByTenantIdAndStatus(tenantId, status, pageable)
                : taskRepository.findByTenantId(tenantId, pageable);
        return page.map(this::buildResponse);
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> listForClient(UUID clientUserId, Pageable pageable) {
        return taskRepository.findByClientUserId(clientUserId, pageable).map(this::buildResponse);
    }

    @Transactional(readOnly = true)
    public TaskResponse get(UUID taskId) {
        ComplianceTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
        assertCanRead(task);
        return buildResponse(task);
    }

    private void assign(ComplianceTask task, UUID userId) {
        User assignee = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (assignee.getRole() != Role.CA_ADMIN && assignee.getRole() != Role.CA_STAFF) {
            throw new BusinessRuleException("Only firm users can be assigned to tasks");
        }
        if (assignee.getTenant() == null || !assignee.getTenant().getId().equals(task.getTenant().getId())) {
            throw new BusinessRuleException("Assignee must belong to the task's firm");
        }

        assignmentRepository.findByTaskIdAndAssigneeId(task.getId(), assignee.getId())
                .ifPresentOrElse(a -> {
                    a.setActive(true);
                }, () -> {
                    TaskAssignment a = TaskAssignment.builder()
                            .task(task)
                            .assignee(assignee)
                            .active(true)
                            .assignedAt(Instant.now())
                            .assignedBy(SecurityUtils.currentUserId())
                            .build();
                    assignmentRepository.save(a);
                });

        notificationService.push(assignee, task.getTenant(), NotificationType.TASK_ASSIGNED,
                "Task assigned",
                "You have been assigned to task: " + task.getTitle(),
                task.getId(), null);
    }

    private TaskResponse buildResponse(ComplianceTask task) {
        TaskResponse res = taskMapper.toResponse(task);
        List<TaskAssignment> assignments = assignmentRepository.findByTaskIdAndActiveTrue(task.getId());
        res.setAssignees(assignments.stream().map(a -> TaskResponse.AssigneeSummary.builder()
                .userId(a.getAssignee().getId())
                .fullName(a.getAssignee().getFullName())
                .email(a.getAssignee().getEmail())
                .build()).toList());
        return res;
    }

    private void assertCanRead(ComplianceTask task) {
        if (SecurityUtils.isSuperAdmin()) return;
        if (SecurityUtils.isClient()) {
            if (!task.getClientUser().getId().equals(SecurityUtils.currentUserId())) {
                throw new ForbiddenException("Not allowed");
            }
            return;
        }
        assertFirmOwns(task);
    }

    private void assertFirmOwns(ComplianceTask task) {
        if (SecurityUtils.isSuperAdmin()) return;
        UUID tenantId = SecurityUtils.currentTenantId();
        if (tenantId == null || !task.getTenant().getId().equals(tenantId)) {
            throw new ForbiddenException("Not allowed");
        }
    }
}
