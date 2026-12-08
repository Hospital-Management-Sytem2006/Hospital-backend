package com.hospital.hospital_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.hospital.hospital_management.entity.Invoice;
import com.hospital.hospital_management.enums.PaymentStatus;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long>, JpaSpecificationExecutor<Invoice> {

    List<Invoice> findByPatientId(Long patientId);
    List<Invoice> findByStatus(PaymentStatus status);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i " +
           "WHERE i.issuedDate BETWEEN :start AND :end AND i.status = 'PAID'")
    BigDecimal sumRevenueBetween(LocalDateTime start, LocalDateTime end);
    // Add this method inside InvoiceRepository interface
    @Query("SELECT FUNCTION('DATE', i.issuedDate), COALESCE(SUM(i.totalAmount), 0) FROM Invoice i " +
        "WHERE i.issuedDate BETWEEN :start AND :end AND i.status = 'PAID' " +
        "GROUP BY FUNCTION('DATE', i.issuedDate) ORDER BY FUNCTION('DATE', i.issuedDate)")
    List<Object[]> sumRevenueGroupedByDate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}