package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.AppointmentResponse;
import com.hospital.hospital_management.entity.Appointment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {PatientMapper.class, DoctorMapper.class, DepartmentMapper.class})
public interface AppointmentMapper {
    AppointmentResponse toResponse(Appointment appointment);
}