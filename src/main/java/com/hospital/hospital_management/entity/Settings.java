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
@Table(name = "settings")
public class Settings extends BaseEntity {

    @Column(nullable = false)
    private String hospitalName;

    private String hospitalPhone;
    private String hospitalAddress;
    private String hospitalEmail;

    @Builder.Default
    private boolean emailNotif = true;

    @Builder.Default
    private boolean lowStockNotif = true;

    @Builder.Default
    private boolean appointmentNotif = true;

    @Builder.Default
    private Integer lowStockThreshold = 10;

    @Builder.Default
    private String dateFormat = "DD/MM/YYYY";
}