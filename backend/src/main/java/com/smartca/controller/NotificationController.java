package com.smartca.controller;

import com.smartca.dto.response.ApiResponse;
import com.smartca.dto.response.NotificationResponse;
import com.smartca.dto.response.PageResponse;
import com.smartca.mapper.NotificationMapper;
import com.smartca.security.SecurityUtils;
import com.smartca.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationMapper notificationMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> list(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                notificationService.list(SecurityUtils.currentUserId(), pageable)
                        .map(notificationMapper::toResponse))));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> unreadCount() {
        long count = notificationService.unreadCount(SecurityUtils.currentUserId());
        return ResponseEntity.ok(ApiResponse.ok(Map.of("unread", count)));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(notificationMapper.toResponse(
                notificationService.markRead(id, SecurityUtils.currentUserId()))));
    }
}
