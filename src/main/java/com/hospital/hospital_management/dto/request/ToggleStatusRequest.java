package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ToggleStatusRequest {

    @NotNull(message = "Enabled flag is required")
    private Boolean enabled;
}