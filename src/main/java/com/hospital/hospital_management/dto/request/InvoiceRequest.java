package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class InvoiceRequest {

    @NotNull(message = "Patient is required")
    private Long patientId;

    private Long appointmentId;

    @NotEmpty(message = "At least one invoice item is required")
    private List<InvoiceItemRequest> items;
}