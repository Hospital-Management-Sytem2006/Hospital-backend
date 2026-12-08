package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.PaymentRequest;
import com.hospital.hospital_management.dto.response.PaymentResponse;

import java.util.List;

public interface PaymentService {

    PaymentResponse recordPayment(PaymentRequest request, Long receivedByUserId);

    List<PaymentResponse> getByInvoice(Long invoiceId);
}