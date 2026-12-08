package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.InvoiceRequest;
import com.hospital.hospital_management.dto.response.InvoiceResponse;
import com.hospital.hospital_management.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface InvoiceService {

    InvoiceResponse create(InvoiceRequest request);

    InvoiceResponse getById(Long id);

    List<InvoiceResponse> getByPatient(Long patientId);

    Page<InvoiceResponse> search(PaymentStatus status, Pageable pageable);

    java.math.BigDecimal getTotalRevenueBetween(LocalDateTime start, LocalDateTime end);
}