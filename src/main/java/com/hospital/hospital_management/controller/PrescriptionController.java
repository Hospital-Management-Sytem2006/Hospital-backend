package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.PrescriptionRequest;
import com.hospital.hospital_management.dto.response.PrescriptionResponse;
import com.hospital.hospital_management.service.PrescriptionService;
import com.hospital.hospital_management.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/prescriptions")
@RequiredArgsConstructor
@Tag(name = "Prescription", description = "Doctor-issued prescriptions with medicine items")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping
    @PreAuthorize("hasAuthority('PRESCRIPTION_CREATE')")
    @Operation(summary = "Create a prescription linked to a medical record")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> create(
            @Valid @RequestBody PrescriptionRequest request) {
        PrescriptionResponse response = prescriptionService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Prescription created successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PRESCRIPTION_READ')")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Prescription retrieved", prescriptionService.getById(id)));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAuthority('PRESCRIPTION_READ')")
    @Operation(summary = "Get all prescriptions for a patient")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success("Prescriptions retrieved",
                prescriptionService.getByPatient(patientId)));
    }

    @GetMapping("/medical-record/{medicalRecordId}")
    @PreAuthorize("hasAuthority('PRESCRIPTION_READ')")
    @Operation(summary = "Get prescriptions issued for a specific medical record")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getByMedicalRecord(
            @PathVariable Long medicalRecordId) {
        return ResponseEntity.ok(ApiResponse.success("Prescriptions retrieved",
                prescriptionService.getByMedicalRecord(medicalRecordId)));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAuthority('PRESCRIPTION_READ')")
    @Operation(summary = "Download prescription as PDF (Patient)")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] pdf = prescriptionService.generatePrescriptionPdf(id);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=prescription_" + id + ".pdf")
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }
}