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
@Table(name = "medicine_categories")
public class MedicineCategory extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    private String description;
}
