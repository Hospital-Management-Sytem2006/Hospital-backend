package com.hospital.hospital_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import com.hospital.hospital_management.enums.AppointmentStatus;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class AppointmentResponse {
    private Long id;
    private PatientResponse patient;
    private DoctorResponse doctor;
    private DepartmentResponse department;
    private LocalDateTime appointmentDate;
    private Integer queueNumber;
    private String reason;
    private AppointmentStatus status;
}