package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.MedicineCategoryRequest;
import com.hospital.hospital_management.dto.response.MedicineCategoryResponse;
import com.hospital.hospital_management.service.MedicineCategoryService;
import com.hospital.hospital_management.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/medicine-categories")
@RequiredArgsConstructor
@Tag(name = "Medicine Category")
public class MedicineCategoryController {

    private final MedicineCategoryService medicineCategoryService;

    @PostMapping
    @PreAuthorize("hasAuthority('MEDICINE_CREATE')")
    public ResponseEntity<ApiResponse<MedicineCategoryResponse>> create(
            @Valid @RequestBody MedicineCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created", medicineCategoryService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MEDICINE_UPDATE')")
    public ResponseEntity<ApiResponse<MedicineCategoryResponse>> update(
            @PathVariable Long id, @Valid @RequestBody MedicineCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Category updated", medicineCategoryService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MEDICINE_DELETE')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        medicineCategoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted", null));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MEDICINE_READ')")
    public ResponseEntity<ApiResponse<List<MedicineCategoryResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Categories retrieved", medicineCategoryService.getAll()));
    }
}