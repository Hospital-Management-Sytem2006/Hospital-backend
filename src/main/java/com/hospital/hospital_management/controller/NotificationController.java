package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.response.NotificationResponse;
import com.hospital.hospital_management.enums.NotificationType;
import com.hospital.hospital_management.service.NotificationService;
import com.hospital.hospital_management.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ApiResponse<List<NotificationResponse>> getAll(
            @RequestParam(required = false) NotificationType type) {
        List<NotificationResponse> result = type != null
                ? notificationService.getMyNotificationsByType(type)
                : notificationService.getMyNotifications();
        return ApiResponse.success("Notifications retrieved", result);
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount() {
        return ApiResponse.success("Unread count", Map.of("count", notificationService.getUnreadCount()));
    }

    @PatchMapping("/{id}/read")
    public ApiResponse<NotificationResponse> markRead(@PathVariable Long id) {
        return ApiResponse.success("Marked as read", notificationService.markRead(id));
    }

    @PatchMapping("/read-all")
    public ApiResponse<Void> markAllRead() {
        notificationService.markAllRead();
        return ApiResponse.success("All marked as read", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        notificationService.delete(id);
        return ApiResponse.success("Notification deleted", null);
    }
}