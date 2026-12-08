package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class UpdateRolePermissionsRequest {

    @NotEmpty(message = "At least one permission is required")
    private Set<Long> permissionIds;
}