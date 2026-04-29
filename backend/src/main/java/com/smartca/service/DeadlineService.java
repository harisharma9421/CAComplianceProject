package com.smartca.service;

import com.smartca.dto.response.DeadlineResponse;
import com.smartca.entity.ComplianceTask;
import com.smartca.entity.Deadline;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import com.smartca.enums.NotificationType;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.mapper.DeadlineMapper;
import com.smartca.repository.ComplianceTaskRepository;
import com.smartca.repository.DeadlineRepository;
import com.smartca.repository.TenantRepository;
import com.smartca.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeadlineService {

    private final DeadlineRepository deadlineRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final ComplianceTaskRepository taskRepository;
    private final DeadlineMapper deadlineMapper;
    private final NotificationService notificationService;

    @Transactional
    public DeadlineResponse create(UUID tenantId, UUID taskId, UUID clientUserId,
                                   String title, String description,
                                   LocalDate dueDate, Integer reminderDaysBefore) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));
        ComplianceTask task = null;
        if (taskId != null) {
            task = taskRepository.findById(taskId)
                    .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
        }
        User client = null;
        if (clientUserId != null) {
            client = userRepository.findById(clientUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Client", clientUserId));
        }
        Deadline d = Deadline.builder()
                .tenant(tenant)
                .task(task)
                .clientUser(client)
                .title(title)
                .description(description)
                .dueDate(dueDate)
                .reminderDaysBefore(reminderDaysBefore == null ? 3 : reminderDaysBefore)
                .completed(false)
                .build();
        return deadlineMapper.toResponse(deadlineRepository.save(d));
    }

    @Transactional(readOnly = true)
    public Page<DeadlineResponse> list(UUID tenantId, Pageable pageable) {
        return deadlineRepository.findByTenantId(tenantId, pageable).map(deadlineMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<DeadlineResponse> listRange(UUID tenantId, LocalDate from, LocalDate to) {
        return deadlineRepository.findByTenantIdAndDueDateBetween(tenantId, from, to)
                .stream().map(deadlineMapper::toResponse).toList();
    }

    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void runDailyReminders() {
        LocalDate today = LocalDate.now();
        List<Deadline> due = deadlineRepository.findByDueDateAndCompletedFalse(today);
        for (Deadline d : due) {
            if (d.getClientUser() != null) {
                notificationService.push(d.getClientUser(), d.getTenant(),
                        NotificationType.DEADLINE_REMINDER,
                        "Deadline today: " + d.getTitle(),
                        "Deadline '" + d.getTitle() + "' is due today.",
                        d.getId(), null);
            }
        }
        log.info("Deadline reminders dispatched for {} entries", due.size());
    }
}
