package com.hospital.hospital_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hospital.hospital_management.entity.Doctor;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long>, JpaSpecificationExecutor<Doctor> {
    List<Doctor> findByDepartmentId(Long departmentId);
    Optional<Doctor> findByUserId(Long userId);
    List<Doctor> findByFullNameContainingIgnoreCase(String keyword);

    List<Doctor> findByFullNameContainingIgnoreCase(String name, Pageable pageable);
}