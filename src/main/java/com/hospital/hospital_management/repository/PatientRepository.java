package com.hospital.hospital_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Pageable;
import com.hospital.hospital_management.entity.Patient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long>, JpaSpecificationExecutor<Patient> {
    Optional<Patient> findByUserId(Long userId);
    List<Patient> findByFullNameContainingIgnoreCase(String keyword);
    Optional<Patient> findByPhone(String phone);

    // Add this method inside PatientRepository interface
    @org.springframework.data.jpa.repository.Query(
        "SELECT COUNT(p) FROM Patient p WHERE FUNCTION('DATE', p.createdAt) = CURRENT_DATE")
    long countTodayRegistered();

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<Patient> findByFullNameContainingIgnoreCaseOrPhoneContaining(String name, String phone, Pageable pageable);
}