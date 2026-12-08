package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.response.NotificationResponse;
import com.hospital.hospital_management.enums.NotificationType;

import java.util.List;

public interface NotificationService {
    List<NotificationResponse> getMyNotifications();
    List<NotificationResponse> getMyNotificationsByType(NotificationType type);
    long getUnreadCount();
    NotificationResponse markRead(Long id);
    void markAllRead();
    void delete(Long id);
    void notifyUser(Long userId, String title, String message, NotificationType type);

    // ✅ Method ថ្មី
    void notifyLowStock(Long medicineId, String medicineName, int currentStock);
}