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
@Table(name = "departments")
public class Department extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;       // Cardiology, Neurology, ICU, Emergency

    private String description;

    @Builder.Default
    private boolean active = true;
}