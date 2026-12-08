package com.hospital.hospital_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.hospital.hospital_management.entity.Bed;
import com.hospital.hospital_management.enums.BedStatus;

import java.util.List;

public interface BedRepository extends JpaRepository<Bed, Long> {
    List<Bed> findByRoomId(Long roomId);
    List<Bed> findByStatus(BedStatus status);
    long countByStatus(BedStatus status);

    @Query("SELECT b.status, COUNT(b) FROM Bed b GROUP BY b.status")
    List<Object[]> countGroupByStatus();
}