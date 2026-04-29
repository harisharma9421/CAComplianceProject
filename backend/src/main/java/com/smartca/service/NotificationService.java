package com.smartca.service;

import com.smartca.entity.Notification;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import com.smartca.enums.NotificationStatus;
import com.smartca.enums.NotificationType;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public Notification push(User recipient, Tenant tenant, NotificationType type,
                             String title, String message, UUID referenceId, String linkUrl) {
        Notification n = Notification.builder()
                .recipient(recipient)
                .tenant(tenant)
                .type(type)
                .status(NotificationStatus.UNREAD)
                .title(title)
                .message(message)
                .linkUrl(linkUrl)
                .referenceId(referenceId)
                .build();
        return notificationRepository.save(n);
    }

    @Transactional(readOnly = true)
    public Page<Notification> list(UUID userId, Pageable pageable) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional
    public Notification markRead(UUID notificationId, UUID recipientId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        if (!n.getRecipient().getId().equals(recipientId)) {
            throw new ResourceNotFoundException("Notification", notificationId);
        }
        n.setStatus(NotificationStatus.READ);
        return n;
    }

    @Transactional(readOnly = true)
    public long unreadCount(UUID userId) {
        return notificationRepository.countByRecipientIdAndStatus(userId, NotificationStatus.UNREAD);
    }
}
