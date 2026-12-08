package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.PermissionResponse;
import com.hospital.hospital_management.entity.Permission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    PermissionResponse toResponse(Permission permission);
}