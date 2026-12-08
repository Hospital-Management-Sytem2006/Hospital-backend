package com.hospital.hospital_management.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AppointmentCancelRequest {
    private String cancellationReason;
}