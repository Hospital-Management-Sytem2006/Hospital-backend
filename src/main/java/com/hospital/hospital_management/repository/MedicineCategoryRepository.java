package com.hospital.hospital_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.hospital_management.entity.MedicineCategory;

public interface MedicineCategoryRepository extends JpaRepository<MedicineCategory, Long> {
    boolean existsByNameIgnoreCase(String name);
}