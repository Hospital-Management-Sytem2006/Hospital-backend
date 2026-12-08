package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AppointmentRescheduleRequest {

    @NotNull(message = "New appointment date is required")
    @Future(message = "New appointment date must be in the future")
    private LocalDateTime newAppointmentDate;

    private String reason;
}