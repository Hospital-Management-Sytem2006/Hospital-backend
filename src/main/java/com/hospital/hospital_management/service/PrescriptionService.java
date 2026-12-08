package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.PrescriptionRequest;
import com.hospital.hospital_management.dto.response.PrescriptionResponse;

import java.util.List;

public interface PrescriptionService {

    PrescriptionResponse create(PrescriptionRequest request);

    PrescriptionResponse getById(Long id);

    List<PrescriptionResponse> getByPatient(Long patientId);

    List<PrescriptionResponse> getByMedicalRecord(Long medicalRecordId);

    byte[] generatePrescriptionPdf(Long id);
}