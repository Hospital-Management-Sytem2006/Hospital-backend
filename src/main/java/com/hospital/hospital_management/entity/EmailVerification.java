package com.hospital.hospital_management.entity;

import com.hospital.hospital_management.entity.base.BaseEntity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder 
@Entity
@Table(name = "email_verifications")
public class EmailVerification extends BaseEntity {

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private java.time.Instant expiryDate;

    @Builder.Default
    private boolean verified = false;
}