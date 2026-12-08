package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.PatientRequest;
import com.hospital.hospital_management.dto.request.PatientUpdateRequest;
import com.hospital.hospital_management.dto.response.PatientResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PatientService {

    PatientResponse create(PatientRequest request);

    PatientResponse update(Long id, PatientUpdateRequest request);

    void delete(Long id);

    PatientResponse getById(Long id);

    PatientResponse getByUserId(Long userId);

    Page<PatientResponse> search(String keyword, String bloodGroup, Pageable pageable);

    PatientResponse createPortalAccount(Long patientId, String username, String email, String rawPassword);
}