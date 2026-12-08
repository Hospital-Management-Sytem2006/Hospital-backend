package com.hospital.hospital_management.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.hospital.hospital_management.dto.request.MedicineRequest;
import com.hospital.hospital_management.dto.response.MedicineResponse;
import com.hospital.hospital_management.entity.Medicine;

@Mapper(componentModel = "spring")
public interface MedicineMapper {

    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "lowStock", expression = "java(medicine.getStock() != null && medicine.getStock() < 10)")
    MedicineResponse toResponse(Medicine medicine);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Medicine toEntity(MedicineRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(MedicineRequest request, @MappingTarget Medicine medicine);
}