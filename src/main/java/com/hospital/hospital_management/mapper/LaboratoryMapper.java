package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.LaboratoryResponse;
import com.hospital.hospital_management.dto.response.LaboratoryResultResponse;
import com.hospital.hospital_management.entity.Laboratory;
import com.hospital.hospital_management.entity.LaboratoryResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {PatientMapper.class, DoctorMapper.class})
public interface LaboratoryMapper {

    LaboratoryResponse toResponse(Laboratory laboratory);

    @Mapping(target = "uploadedByName", source = "uploadedBy.fullName")
    LaboratoryResultResponse resultToResponse(LaboratoryResult result);
}