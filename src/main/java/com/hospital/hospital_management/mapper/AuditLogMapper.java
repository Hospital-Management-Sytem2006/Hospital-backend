package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.AuditLogResponse;
import com.hospital.hospital_management.entity.AuditLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {

    @Mapping(target = "userName", source = "user.username")
    AuditLogResponse toResponse(AuditLog auditLog);
}