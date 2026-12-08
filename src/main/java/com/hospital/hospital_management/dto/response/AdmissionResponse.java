package com.hospital.hospital_management.dto.response;

import com.hospital.hospital_management.enums.AdmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class AdmissionResponse {
    private Long id;
    private PatientResponse patient;
    private BedResponse bed;
    private String roomNumber;
    private DoctorResponse doctor;
    private LocalDateTime admissionDate;
    private LocalDateTime dischargeDate;
    private AdmissionStatus status;
}