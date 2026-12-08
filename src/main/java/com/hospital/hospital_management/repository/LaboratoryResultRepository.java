package com.hospital.hospital_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.hospital_management.entity.LaboratoryResult;

import java.util.Optional;

public interface LaboratoryResultRepository extends JpaRepository<LaboratoryResult, Long> {
    Optional<LaboratoryResult> findByLaboratoryId(Long laboratoryId);
}