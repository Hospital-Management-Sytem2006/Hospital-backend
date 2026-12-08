package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.MedicalRecordRequest;
import com.hospital.hospital_management.dto.request.MedicalRecordUpdateRequest;
import com.hospital.hospital_management.dto.response.MedicalRecordResponse;
import com.hospital.hospital_management.service.MedicalRecordService;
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
@RequestMapping("/api/v1/medical-records")
@RequiredArgsConstructor
@Tag(name = "Medical Record", description = "Doctor diagnosis, symptoms, and treatment notes")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @PostMapping
    @PreAuthorize("hasAuthority('MEDICAL_RECORD_CREATE')")
    @Operation(summary = "Create a new medical record (Doctor only)")
    public ResponseEntity<ApiResponse<MedicalRecordResponse>> create(
            @Valid @RequestBody MedicalRecordRequest request) {
        MedicalRecordResponse response = medicalRecordService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Medical record created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MEDICAL_RECORD_UPDATE')")
    @Operation(summary = "Update an existing medical record")
    public ResponseEntity<ApiResponse<MedicalRecordResponse>> update(
            @PathVariable Long id, @Valid @RequestBody MedicalRecordUpdateRequest request) {
        MedicalRecordResponse response = medicalRecordService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Medical record updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a medical record (Admin only — audit sensitive)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        medicalRecordService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Medical record deleted successfully", null));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MEDICAL_RECORD_READ')")
    public ResponseEntity<ApiResponse<MedicalRecordResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Medical record retrieved", medicalRecordService.getById(id)));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAuthority('MEDICAL_RECORD_READ')")
    @Operation(summary = "Get patient's full medical history (most recent first)")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponse>>> getByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success("Medical history retrieved",
                medicalRecordService.getByPatient(patientId)));
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAuthority('MEDICAL_RECORD_READ')")
    @Operation(summary = "Get all records created by a specific doctor")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponse>>> getByDoctor(@PathVariable Long doctorId) {
        return ResponseEntity.ok(ApiResponse.success("Records retrieved", medicalRecordService.getByDoctor(doctorId)));
    }
}