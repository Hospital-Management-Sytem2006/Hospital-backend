package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BedRequest {

    @NotNull(message = "Room is required")
    private Long roomId;

    @NotBlank(message = "Bed number is required")
    private String bedNumber;
}