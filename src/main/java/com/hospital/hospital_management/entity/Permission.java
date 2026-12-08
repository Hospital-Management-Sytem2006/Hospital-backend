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
@Table(name = "permissions")
public class Permission extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;      // e.g. PATIENT_CREATE, MEDICINE_DELETE

    private String description;
}