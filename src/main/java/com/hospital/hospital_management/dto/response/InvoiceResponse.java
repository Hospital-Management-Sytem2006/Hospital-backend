package com.hospital.hospital_management.dto.response;

import com.hospital.hospital_management.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class InvoiceResponse {
    private Long id;
    private PatientResponse patient;
    private Long appointmentId;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal balanceDue;
    private PaymentStatus status;
    private LocalDateTime issuedDate;
    private List<InvoiceItemResponse> items;
}