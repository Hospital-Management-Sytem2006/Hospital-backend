package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.DepartmentRequest;
import com.hospital.hospital_management.dto.response.DepartmentResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.util.List;

public interface DepartmentService {

    DepartmentResponse create(DepartmentRequest request);

    DepartmentResponse update(Long id, DepartmentRequest request);

    void delete(Long id);

    DepartmentResponse getById(Long id);

    List<DepartmentResponse> getAll();

    Page<DepartmentResponse> search(String keyword, Pageable pageable);
}