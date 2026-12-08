package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.DoctorRequest;
import com.hospital.hospital_management.dto.request.DoctorUpdateRequest;
import com.hospital.hospital_management.dto.response.DoctorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DoctorService {

    DoctorResponse create(DoctorRequest request);

    DoctorResponse update(Long id, DoctorUpdateRequest request);

    void delete(Long id);

    DoctorResponse getById(Long id);

    List<DoctorResponse> getByDepartment(Long departmentId);

    Page<DoctorResponse> search(String keyword, Long departmentId, Boolean active, Pageable pageable);

    DoctorResponse uploadImage(Long id, MultipartFile file);
}