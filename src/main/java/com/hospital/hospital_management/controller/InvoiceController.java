package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.InvoiceRequest;
import com.hospital.hospital_management.dto.response.InvoiceResponse;
import com.hospital.hospital_management.enums.PaymentStatus;
import com.hospital.hospital_management.service.InvoiceService;
import com.hospital.hospital_management.util.ApiResponse;
import com.hospital.hospital_management.util.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoice", description = "Billing invoice generation and retrieval")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @PostMapping
    @PreAuthorize("hasAuthority('INVOICE_CREATE')")
    @Operation(summary = "Create an invoice (Consultation + Medicine + Lab + Service Charge items)")
    public ResponseEntity<ApiResponse<InvoiceResponse>> create(
            @Valid @RequestBody InvoiceRequest request) {
        InvoiceResponse response = invoiceService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Invoice created successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('INVOICE_READ')")
    public ResponseEntity<ApiResponse<InvoiceResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Invoice retrieved", invoiceService.getById(id)));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAuthority('INVOICE_READ')")
    @Operation(summary = "Get all invoices for a patient")
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success("Invoices retrieved", invoiceService.getByPatient(patientId)));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('INVOICE_READ')")
    @Operation(summary = "Search invoices by payment status with pagination")
    public ResponseEntity<ApiResponse<PageResponse<InvoiceResponse>>> search(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "issuedDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<InvoiceResponse> response =
                PageResponse.from(invoiceService.search(status, pageable));

        return ResponseEntity.ok(ApiResponse.success("Search results", response));
    }
}