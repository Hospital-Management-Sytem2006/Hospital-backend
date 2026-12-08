package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.CreatePortalAccountRequest;
import com.hospital.hospital_management.dto.request.PatientRequest;
import com.hospital.hospital_management.dto.request.PatientUpdateRequest;
import com.hospital.hospital_management.dto.response.PatientResponse;
import com.hospital.hospital_management.security.CustomUserDetails;
import com.hospital.hospital_management.service.PatientService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Tag(name = "Patient", description = "Patient CRUD, search, and portal account management")
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    @PreAuthorize("hasAuthority('PATIENT_CREATE')")
    @Operation(summary = "Register a new patient (Receptionist / Admin)")
    public ResponseEntity<ApiResponse<PatientResponse>> create(
            @Valid @RequestBody PatientRequest request) {
        PatientResponse response = patientService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Patient registered successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PATIENT_UPDATE')")
    @Operation(summary = "Update patient information")
    public ResponseEntity<ApiResponse<PatientResponse>> update(
            @PathVariable Long id, @Valid @RequestBody PatientUpdateRequest request) {
        PatientResponse response = patientService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Patient updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PATIENT_DELETE')")
    @Operation(summary = "Delete a patient record")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        patientService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Patient deleted successfully", null));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PATIENT_READ')")
    @Operation(summary = "Get patient by ID")
    public ResponseEntity<ApiResponse<PatientResponse>> getById(@PathVariable Long id) {
        PatientResponse response = patientService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Patient retrieved", response));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get logged-in patient's own profile")
    public ResponseEntity<ApiResponse<PatientResponse>> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        PatientResponse response = patientService.getByUserId(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", response));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('PATIENT_READ')")
    @Operation(summary = "Search/filter patients with pagination")
    public ResponseEntity<ApiResponse<PageResponse<PatientResponse>>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<PatientResponse> response =
                PageResponse.from(patientService.search(keyword, bloodGroup, pageable));

        return ResponseEntity.ok(ApiResponse.success("Search results", response));
    }

    @PostMapping("/{id}/portal-account")
    @PreAuthorize("hasAuthority('PATIENT_UPDATE')")
    @Operation(summary = "Create a portal login account for an existing walk-in patient")
    public ResponseEntity<ApiResponse<PatientResponse>> createPortalAccount(
            @PathVariable Long id, @Valid @RequestBody CreatePortalAccountRequest request) {
        PatientResponse response = patientService.createPortalAccount(
                id, request.getUsername(), request.getEmail(), request.getPassword());
        return ResponseEntity.ok(ApiResponse.success("Portal account created successfully", response));
    }
}