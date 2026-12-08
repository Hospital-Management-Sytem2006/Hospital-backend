package com.hospital.hospital_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class MedicalRecordResponse {
    private Long id;
    private PatientResponse patient;
    private DoctorResponse doctor;
    private Long appointmentId;
    private String symptoms;
    private String diagnosis;
    private String treatment;
    private String note;
    private LocalDateTime recordDate;
}