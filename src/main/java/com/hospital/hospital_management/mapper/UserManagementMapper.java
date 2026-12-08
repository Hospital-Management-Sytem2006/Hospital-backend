package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.UserManagementResponse;
import com.hospital.hospital_management.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = RoleMapper.class)
public interface UserManagementMapper {
    UserManagementResponse toResponse(User user);
}