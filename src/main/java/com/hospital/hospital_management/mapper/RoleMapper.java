package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.RoleResponse;
import com.hospital.hospital_management.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = PermissionMapper.class)
public interface RoleMapper {

    @Mapping(target = "userCount", ignore = true)   // computed in service
    RoleResponse toResponse(Role role);
}