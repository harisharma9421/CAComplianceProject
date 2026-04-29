package com.smartca.dto.response;

import com.smartca.enums.NotificationStatus;
import com.smartca.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private UUID id;
    private NotificationType type;
    private NotificationStatus status;
    private String title;
    private String message;
    private String linkUrl;
    private UUID referenceId;
    private Instant createdAt;
}
