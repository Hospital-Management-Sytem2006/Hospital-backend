package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.PaymentRequest;
import com.hospital.hospital_management.dto.response.PaymentResponse;
import com.hospital.hospital_management.security.CustomUserDetails;
import com.hospital.hospital_management.service.PaymentService;
import com.hospital.hospital_management.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payment", description = "Record payments against invoices (supports partial payment)")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasAuthority('PAYMENT_CREATE')")
    @Operation(summary = "Record a payment (full or partial) for an invoice")
    public ResponseEntity<ApiResponse<PaymentResponse>> recordPayment(
            @Valid @RequestBody PaymentRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        PaymentResponse response = paymentService.recordPayment(request, userDetails.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment recorded successfully", response));
    }

    @GetMapping("/invoice/{invoiceId}")
    @PreAuthorize("hasAuthority('INVOICE_READ')")
    @Operation(summary = "Get all payments made against an invoice")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getByInvoice(@PathVariable Long invoiceId) {
        return ResponseEntity.ok(ApiResponse.success("Payments retrieved", paymentService.getByInvoice(invoiceId)));
    }
}