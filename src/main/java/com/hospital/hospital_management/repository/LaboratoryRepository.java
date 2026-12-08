package com.hospital.hospital_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.hospital_management.entity.Laboratory;
import com.hospital.hospital_management.enums.LabTestStatus;

import java.util.List;

public interface LaboratoryRepository extends JpaRepository<Laboratory, Long> {
    List<Laboratory> findByPatientId(Long patientId);
    List<Laboratory> findByStatus(LabTestStatus status);
}