package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.PrescriptionItemResponse;
import com.hospital.hospital_management.dto.response.PrescriptionResponse;
import com.hospital.hospital_management.entity.Prescription;
import com.hospital.hospital_management.entity.PrescriptionItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {PatientMapper.class, DoctorMapper.class})
public interface PrescriptionMapper {

    @Mapping(target = "medicalRecordId", source = "medicalRecord.id")
    PrescriptionResponse toResponse(Prescription prescription);

    @Mapping(target = "medicineId", source = "medicine.id")
    @Mapping(target = "medicineName", source = "medicine.name")
    PrescriptionItemResponse itemToResponse(PrescriptionItem item);
}