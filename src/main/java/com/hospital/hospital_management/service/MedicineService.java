package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.MedicineRequest;
import com.hospital.hospital_management.dto.response.MedicineResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MedicineService {

    MedicineResponse create(MedicineRequest request);

    MedicineResponse update(Long id, MedicineRequest request);

    void delete(Long id);

    MedicineResponse getById(Long id);

    Page<MedicineResponse> search(String keyword, Long categoryId, Boolean lowStockOnly, Pageable pageable);

    List<MedicineResponse> getLowStockAlerts();

    MedicineResponse adjustStock(Long id, int quantityChange, String reason);
}