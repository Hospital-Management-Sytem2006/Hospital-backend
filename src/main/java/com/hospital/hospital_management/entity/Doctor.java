package com.hospital.hospital_management.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

import com.hospital.hospital_management.entity.base.BaseEntity;
import com.hospital.hospital_management.enums.Gender;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder 
@Entity
@Table(name = "doctors")
public class Doctor extends BaseEntity {

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    private String fullName;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String phone;
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    private String specialty;
    private Integer experienceYears;
    private String image;

    @Builder.Default
    private boolean active = true;
}