package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomRequest {

    @NotBlank(message = "Room number is required")
    private String roomNumber;

    @NotNull(message = "Department is required")
    private Long departmentId;

    @NotBlank(message = "Room type is required")
    private String roomType;   // General, ICU, VIP

    @NotNull
    @Positive(message = "Capacity must be positive")
    private Integer capacity;
}