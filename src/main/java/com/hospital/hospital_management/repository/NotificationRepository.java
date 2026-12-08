package com.hospital.hospital_management.repository;

import com.hospital.hospital_management.entity.Notification;
import com.hospital.hospital_management.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Notification> findByUserIdAndTypeOrderByCreatedAtDesc(Long userId, NotificationType type);
    long countByUserIdAndIsReadFalse(Long userId);
}