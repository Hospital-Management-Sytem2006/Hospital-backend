package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.MedicalRecordResponse;
import com.hospital.hospital_management.entity.MedicalRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {PatientMapper.class, DoctorMapper.class})
public interface MedicalRecordMapper {

    @Mapping(target = "appointmentId", source = "appointment.id")
    MedicalRecordResponse toResponse(MedicalRecord medicalRecord);
}