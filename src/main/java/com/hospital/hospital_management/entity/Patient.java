package com.hospital.hospital_management.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

import com.hospital.hospital_management.entity.base.BaseEntity;
import com.hospital.hospital_management.enums.BloodGroup;
import com.hospital.hospital_management.enums.Gender;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder 
@Entity
@Table(name = "patients")
public class Patient extends BaseEntity {

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;             // nullable — patient portal account optional

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    private BloodGroup bloodGroup;

    private String address;
    private String phone;
    private String emergencyContact;

    @Column(length = 1000)
    private String allergies;

    private String insuranceProvider;
    private String insuranceNumber;
}