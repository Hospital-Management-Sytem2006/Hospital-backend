package com.hospital.hospital_management.dto.response;

import com.hospital.hospital_management.enums.LabTestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class LaboratoryResponse {
    private Long id;
    private PatientResponse patient;
    private DoctorResponse doctor;
    private String testType;
    private LocalDateTime requestDate;
    private LabTestStatus status;
    private LaboratoryResultResponse result;
}