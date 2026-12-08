package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleRequest {

    @NotBlank(message = "Role name is required")
    private String name;   // must match a RoleName enum value

    private String description;
}