package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.DoctorRequest;
import com.hospital.hospital_management.dto.request.DoctorUpdateRequest;
import com.hospital.hospital_management.dto.response.DoctorResponse;
import com.hospital.hospital_management.service.DoctorService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctor", description = "Doctor CRUD, search, filter, and image upload")
public class DoctorController {

    private final DoctorService doctorService;

    @PostMapping
    @PreAuthorize("hasAuthority('DOCTOR_CREATE')")
    @Operation(summary = "Create a new doctor (optionally with portal login account)")
    public ResponseEntity<ApiResponse<DoctorResponse>> create(
            @Valid @RequestBody DoctorRequest request) {
        DoctorResponse response = doctorService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Doctor created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('DOCTOR_UPDATE')")
    @Operation(summary = "Update an existing doctor")
    public ResponseEntity<ApiResponse<DoctorResponse>> update(
            @PathVariable Long id, @Valid @RequestBody DoctorUpdateRequest request) {
        DoctorResponse response = doctorService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Doctor updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DOCTOR_DELETE')")
    @Operation(summary = "Delete a doctor")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Doctor deleted successfully", null));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('DOCTOR_READ')")
    @Operation(summary = "Get doctor by ID")
    public ResponseEntity<ApiResponse<DoctorResponse>> getById(@PathVariable Long id) {
        DoctorResponse response = doctorService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Doctor retrieved", response));
    }

    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasAuthority('DOCTOR_READ')")
    @Operation(summary = "Get all doctors in a specific department")
    public ResponseEntity<ApiResponse<List<DoctorResponse>>> getByDepartment(
            @PathVariable Long departmentId) {
        List<DoctorResponse> response = doctorService.getByDepartment(departmentId);
        return ResponseEntity.ok(ApiResponse.success("Doctors retrieved", response));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('DOCTOR_READ')")
    @Operation(summary = "Search/filter doctors with pagination")
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<DoctorResponse> response =
                PageResponse.from(doctorService.search(keyword, departmentId, active, pageable));

        return ResponseEntity.ok(ApiResponse.success("Search results", response));
    }

    @PostMapping(value = "/{id}/image", consumes = "multipart/form-data")
    @PreAuthorize("hasAuthority('DOCTOR_UPDATE')")
    @Operation(summary = "Upload doctor profile image")
    public ResponseEntity<ApiResponse<DoctorResponse>> uploadImage(
            @PathVariable Long id, @RequestParam("file") MultipartFile file) {
        DoctorResponse response = doctorService.uploadImage(id, file);
        return ResponseEntity.ok(ApiResponse.success("Image uploaded successfully", response));
    }
}