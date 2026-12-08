package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.LaboratoryRequest;
import com.hospital.hospital_management.dto.response.LaboratoryResponse;
import com.hospital.hospital_management.enums.LabTestStatus;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface LaboratoryService {

    LaboratoryResponse request(LaboratoryRequest request);

    LaboratoryResponse updateStatus(Long id, LabTestStatus status);

    LaboratoryResponse uploadResult(Long id, String resultDetails, MultipartFile file, Long uploadedByUserId);

    LaboratoryResponse getById(Long id);

    List<LaboratoryResponse> getByPatient(Long patientId);

    List<LaboratoryResponse> getByStatus(LabTestStatus status);
}