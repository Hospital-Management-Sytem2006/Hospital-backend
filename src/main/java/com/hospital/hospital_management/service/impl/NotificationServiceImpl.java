package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.response.NotificationResponse;
import com.hospital.hospital_management.entity.Notification;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.NotificationType;
import com.hospital.hospital_management.enums.RoleName;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.exception.UnauthorizedException;
import com.hospital.hospital_management.repository.NotificationRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.security.CustomUserDetails;
import com.hospital.hospital_management.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    private Long currentUserId() {
        CustomUserDetails principal = (CustomUserDetails) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return principal.getId();
    }

    @Override
    public List<NotificationResponse> getMyNotifications() {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(currentUserId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    public List<NotificationResponse> getMyNotificationsByType(NotificationType type) {
        return notificationRepository.findByUserIdAndTypeOrderByCreatedAtDesc(currentUserId(), type)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public long getUnreadCount() {
        return notificationRepository.countByUserIdAndIsReadFalse(currentUserId());
    }

    @Override
    @Transactional
    public NotificationResponse markRead(Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!n.getUser().getId().equals(currentUserId())) {
            throw new UnauthorizedException("Not your notification");
        }
        n.setRead(true);
        return toResponse(notificationRepository.save(n));
    }

    @Override
    @Transactional
    public void markAllRead() {
        List<Notification> unread = notificationRepository.findByUserIdOrderByCreatedAtDesc(currentUserId())
                .stream().filter(n -> !n.isRead()).toList();
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }

    @Override
    public void delete(Long id) {
        notificationRepository.deleteById(id);
    }

    @Override
    public void notifyUser(Long userId, String title, String message, NotificationType type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Notification n = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .isRead(false)
                .build();
        notificationRepository.save(n);
    }

    // ✅ Implementation ថ្មី
    @Override
    @Transactional
    public void notifyLowStock(Long medicineId, String medicineName, int currentStock) {
        List<User> recipients = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream()
                        .anyMatch(r -> r.getName() == RoleName.ADMIN || r.getName() == RoleName.PHARMACIST))
                .toList();

        String title = "Low Stock Alert";
        String message = String.format("Medicine \"%s\" is running low (stock: %d).", medicineName, currentStock);

        List<Notification> notifications = recipients.stream()
                .map(u -> buildNotification(u, title, message))   // ✅ ហៅ method ជំនួស lambda ដោយផ្ទាល់
                .toList();

        notificationRepository.saveAll(notifications);
    }

    // ✅ Method ថ្មី — Explicit return type ជួយ compiler infer បានត្រឹមត្រូវ
    private Notification buildNotification(User user, String title, String message) {
        return Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(NotificationType.LOW_STOCK_ALERT)
                .isRead(false)
                .build();
    }
    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType())
                .isRead(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}