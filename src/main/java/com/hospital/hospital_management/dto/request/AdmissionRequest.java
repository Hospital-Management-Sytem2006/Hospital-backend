package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdmissionRequest {

    @NotNull(message = "Patient is required")
    private Long patientId;

    @NotNull(message = "Bed is required")
    private Long bedId;

    private Long doctorId;
}