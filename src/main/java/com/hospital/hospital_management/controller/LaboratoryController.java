package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.LaboratoryRequest;
import com.hospital.hospital_management.dto.response.LaboratoryResponse;
import com.hospital.hospital_management.enums.LabTestStatus;
import com.hospital.hospital_management.security.CustomUserDetails;
import com.hospital.hospital_management.service.LaboratoryService;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import com.hospital.hospital_management.config.AppProperties;

@RestController
@RequestMapping("/api/v1/laboratories")
@RequiredArgsConstructor
@Tag(name = "Laboratory", description = "Doctor test requests and lab staff result uploads")
public class LaboratoryController {

    private final LaboratoryService laboratoryService;
    private final AppProperties appProperties;  
    @PostMapping
    @PreAuthorize("hasAuthority('LAB_REQUEST_CREATE')")
    @Operation(summary = "Doctor requests a laboratory test")
    public ResponseEntity<ApiResponse<LaboratoryResponse>> request(
            @Valid @RequestBody LaboratoryRequest request) {
        LaboratoryResponse response = laboratoryService.request(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Lab test requested successfully", response));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('LAB_REQUEST_READ')")
    @Operation(summary = "Update lab request status (e.g. IN_PROGRESS)")
    public ResponseEntity<ApiResponse<LaboratoryResponse>> updateStatus(
            @PathVariable Long id, @RequestParam LabTestStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", laboratoryService.updateStatus(id, status)));
    }

    @PostMapping(value = "/{id}/result", consumes = "multipart/form-data")
    @PreAuthorize("hasAuthority('LAB_RESULT_UPLOAD')")
    @Operation(summary = "Upload lab result (details + optional PDF file) — marks test as COMPLETED")
    public ResponseEntity<ApiResponse<LaboratoryResponse>> uploadResult(
            @PathVariable Long id,
            @RequestParam String resultDetails,
            @RequestParam(required = false) MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        LaboratoryResponse response = laboratoryService.uploadResult(id, resultDetails, file, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Lab result uploaded successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('LAB_REQUEST_READ')")
    public ResponseEntity<ApiResponse<LaboratoryResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Lab request retrieved", laboratoryService.getById(id)));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAuthority('LAB_REQUEST_READ')")
    @Operation(summary = "Get all lab tests for a patient")
    public ResponseEntity<ApiResponse<List<LaboratoryResponse>>> getByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success("Lab tests retrieved", laboratoryService.getByPatient(patientId)));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('LAB_REQUEST_READ')")
    @Operation(summary = "Get lab requests filtered by status (for Lab Staff queue view)")
    public ResponseEntity<ApiResponse<List<LaboratoryResponse>>> getByStatus(@PathVariable LabTestStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Lab requests retrieved", laboratoryService.getByStatus(status)));
    }
    @GetMapping("/{id}/result/file")
@PreAuthorize("hasAuthority('LAB_REQUEST_READ')")
@Operation(summary = "Download lab result PDF (login required)")
public ResponseEntity<Resource> downloadResultFile(@PathVariable Long id) {
    LaboratoryResponse lab = laboratoryService.getById(id);

    if (lab.getResult() == null || lab.getResult().getResultFileUrl() == null) {
        return ResponseEntity.notFound().build();
    }

    // ទាញយកតែឈ្មោះឯកសារ (ការពារ path traversal)
    String fileName = Paths.get(lab.getResult().getResultFileUrl()).getFileName().toString();
    Path file = Paths.get(appProperties.getFile().getUploadDir(), "lab-results", fileName)
                     .toAbsolutePath().normalize();

    if (!file.toFile().exists()) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
            .body(new FileSystemResource(file));
}
}