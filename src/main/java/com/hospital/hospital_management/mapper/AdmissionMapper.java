package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.AdmissionResponse;
import com.hospital.hospital_management.entity.Admission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {PatientMapper.class, DoctorMapper.class, RoomMapper.class})
public interface AdmissionMapper {

    @Mapping(target = "bed", source = "bed")
    @Mapping(target = "roomNumber", source = "bed.room.roomNumber")
    AdmissionResponse toResponse(Admission admission);
}