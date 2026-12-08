package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.request.MedicineCategoryRequest;
import com.hospital.hospital_management.dto.response.MedicineCategoryResponse;
import com.hospital.hospital_management.entity.MedicineCategory;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MedicineCategoryMapper {

    MedicineCategoryResponse toResponse(MedicineCategory category);

    MedicineCategory toEntity(MedicineCategoryRequest request);

    void updateEntityFromRequest(MedicineCategoryRequest request, @MappingTarget MedicineCategory category);
}