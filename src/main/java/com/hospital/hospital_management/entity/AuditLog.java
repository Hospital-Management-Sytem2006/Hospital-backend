package com.hospital.hospital_management.entity;

import com.hospital.hospital_management.entity.base.BaseEntity;
import com.hospital.hospital_management.enums.AuditAction;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "audit_logs")
public class AuditLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private AuditAction action;

    private String entityName;
    private Long entityId;

    @Column(length = 2000)
    private String details;

    private String ipAddress;
}