package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.MedicalRecordRequest;
import com.hospital.hospital_management.dto.request.MedicalRecordUpdateRequest;
import com.hospital.hospital_management.dto.response.MedicalRecordResponse;

import java.util.List;

public interface MedicalRecordService {

    MedicalRecordResponse create(MedicalRecordRequest request);

    MedicalRecordResponse update(Long id, MedicalRecordUpdateRequest request);

    void delete(Long id);   // now performs SOFT delete via @SQLDelete

    MedicalRecordResponse restore(Long id);   // Admin-only recovery

    MedicalRecordResponse getById(Long id);

    List<MedicalRecordResponse> getByPatient(Long patientId);

    List<MedicalRecordResponse> getByDoctor(Long doctorId);

    List<MedicalRecordResponse> getAllDeleted();   // Admin-only audit view
}