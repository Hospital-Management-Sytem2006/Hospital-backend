package com.hospital.hospital_management.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

import com.hospital.hospital_management.entity.base.BaseEntity;
import com.hospital.hospital_management.enums.LabTestStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder 
@Entity
@Table(name = "laboratories")
public class Laboratory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    private String testType;   // Blood Test, Urine Test, X-ray, MRI, CT Scan

    private LocalDateTime requestDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private LabTestStatus status = LabTestStatus.REQUESTED;
}