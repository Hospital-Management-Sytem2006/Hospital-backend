package com.hospital.hospital_management.entity;

import com.hospital.hospital_management.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "login_attempts")
public class LoginAttempt extends BaseEntity {

    @Column(nullable = false)
    private String identifier;   // username/email being attempted

    @Column(nullable = false)
    private String ipAddress;

    @Builder.Default
    private int failedCount = 0;

    private LocalDateTime lockedUntil;

    private LocalDateTime lastAttemptAt;
}