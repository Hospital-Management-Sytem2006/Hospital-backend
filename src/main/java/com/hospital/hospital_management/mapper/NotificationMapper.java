package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.NotificationResponse;
import com.hospital.hospital_management.entity.Notification;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    NotificationResponse toResponse(Notification notification);
}