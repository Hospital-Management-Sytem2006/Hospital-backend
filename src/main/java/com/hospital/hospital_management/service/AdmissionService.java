package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.AdmissionRequest;
import com.hospital.hospital_management.dto.response.AdmissionResponse;

import java.util.List;

public interface AdmissionService {

    AdmissionResponse admit(AdmissionRequest request);

    AdmissionResponse discharge(Long id);

    AdmissionResponse transferBed(Long id, Long newBedId);

    AdmissionResponse getById(Long id);

    List<AdmissionResponse> getByPatient(Long patientId);

    List<AdmissionResponse> getActiveAdmissions();
}