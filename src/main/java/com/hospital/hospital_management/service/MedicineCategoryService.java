package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.MedicineCategoryRequest;
import com.hospital.hospital_management.dto.response.MedicineCategoryResponse;

import java.util.List;

public interface MedicineCategoryService {
    MedicineCategoryResponse create(MedicineCategoryRequest request);
    MedicineCategoryResponse update(Long id, MedicineCategoryRequest request);
    void delete(Long id);
    List<MedicineCategoryResponse> getAll();
}