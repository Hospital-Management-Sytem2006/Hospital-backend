package com.hospital.hospital_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class PrescriptionResponse {
    private Long id;
    private Long medicalRecordId;
    private DoctorResponse doctor;
    private PatientResponse patient;
    private LocalDateTime prescriptionDate;
    private List<PrescriptionItemResponse> items;
}