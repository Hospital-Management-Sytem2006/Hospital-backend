package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.AdmissionRequest;
import com.hospital.hospital_management.dto.response.AdmissionResponse;
import com.hospital.hospital_management.service.AdmissionService;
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
@RequestMapping("/api/v1/admissions")
@RequiredArgsConstructor
@Tag(name = "Admission", description = "Patient ward admission, discharge, and bed transfer")
public class AdmissionController {

    private final AdmissionService admissionService;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMISSION_MANAGE')")
    @Operation(summary = "Admit a patient to an available bed")
    public ResponseEntity<ApiResponse<AdmissionResponse>> admit(@Valid @RequestBody AdmissionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Patient admitted successfully", admissionService.admit(request)));
    }

    @PatchMapping("/{id}/discharge")
    @PreAuthorize("hasAuthority('ADMISSION_MANAGE')")
    @Operation(summary = "Discharge a patient — frees the bed")
    public ResponseEntity<ApiResponse<AdmissionResponse>> discharge(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Patient discharged successfully", admissionService.discharge(id)));
    }

    @PatchMapping("/{id}/transfer")
    @PreAuthorize("hasAuthority('ADMISSION_MANAGE')")
    @Operation(summary = "Transfer patient to a different bed")
    public ResponseEntity<ApiResponse<AdmissionResponse>> transfer(
            @PathVariable Long id, @RequestParam Long newBedId) {
        return ResponseEntity.ok(ApiResponse.success("Patient transferred successfully",
                admissionService.transferBed(id, newBedId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMISSION_MANAGE')")
    public ResponseEntity<ApiResponse<AdmissionResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Admission retrieved", admissionService.getById(id)));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAuthority('ADMISSION_MANAGE')")
    @Operation(summary = "Get admission history for a patient")
    public ResponseEntity<ApiResponse<List<AdmissionResponse>>> getByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success("Admissions retrieved", admissionService.getByPatient(patientId)));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAuthority('ADMISSION_MANAGE') or hasAuthority('DASHBOARD_VIEW')")
    @Operation(summary = "Get all currently admitted patients")
    public ResponseEntity<ApiResponse<List<AdmissionResponse>>> getActive() {
        return ResponseEntity.ok(ApiResponse.success("Active admissions retrieved", admissionService.getActiveAdmissions()));
    }
}