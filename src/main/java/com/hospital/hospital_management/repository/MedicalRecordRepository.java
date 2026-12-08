package com.hospital.hospital_management.repository;

import com.hospital.hospital_management.entity.MedicalRecord;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    List<MedicalRecord> findByPatientIdOrderByRecordDateDesc(Long patientId);
    List<MedicalRecord> findByDoctorId(Long doctorId);

    // Native query bypasses @SQLRestriction — for Admin audit/recovery purposes only
    @Query(value = "SELECT * FROM medical_records WHERE id = :id", nativeQuery = true)
    Optional<MedicalRecord> findByIdIncludingDeleted(Long id);

    @Query(value = "SELECT * FROM medical_records WHERE deleted = true ORDER BY deleted_at DESC", nativeQuery = true)
    List<MedicalRecord> findAllDeleted();
}