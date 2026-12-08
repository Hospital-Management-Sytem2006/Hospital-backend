package com.hospital.hospital_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.hospital.hospital_management.entity.Medicine;

import java.time.LocalDate;
import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long>, JpaSpecificationExecutor<Medicine> {

    List<Medicine> findByNameContainingIgnoreCase(String keyword);

    @Query("SELECT m FROM Medicine m WHERE m.stock < :threshold")
    List<Medicine> findLowStock(int threshold);

    List<Medicine> findByExpiredDateBefore(LocalDate date);
    List<Medicine> findByStockLessThan(int threshold);
}