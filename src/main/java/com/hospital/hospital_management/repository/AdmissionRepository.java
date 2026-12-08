package com.hospital.hospital_management.repository;

import com.hospital.hospital_management.entity.Admission;
import com.hospital.hospital_management.entity.Appointment;
import com.hospital.hospital_management.enums.AdmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;


import java.time.LocalDateTime;
import java.util.List;

public interface AdmissionRepository extends JpaRepository<Admission, Long> {
    List<Admission> findByPatientId(Long patientId);
    List<Admission> findByStatus(AdmissionStatus status);
    long countByAdmissionDateBetween(LocalDateTime start, LocalDateTime end);

    List<Appointment> findByPatient_FullNameContainingIgnoreCase(String name, Pageable pageable);
}