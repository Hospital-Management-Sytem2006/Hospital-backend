package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.MedicineRequest;
import com.hospital.hospital_management.dto.request.StockAdjustmentRequest;
import com.hospital.hospital_management.dto.response.MedicineResponse;
import com.hospital.hospital_management.service.MedicineService;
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
@RequestMapping("/api/v1/medicines")
@RequiredArgsConstructor
@Tag(name = "Medicine", description = "Medicine CRUD, stock management, low-stock alerts")
public class MedicineController {

    private final MedicineService medicineService;

    @PostMapping
    @PreAuthorize("hasAuthority('MEDICINE_CREATE')")
    public ResponseEntity<ApiResponse<MedicineResponse>> create(
            @Valid @RequestBody MedicineRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Medicine created successfully", medicineService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MEDICINE_UPDATE')")
    public ResponseEntity<ApiResponse<MedicineResponse>> update(
            @PathVariable Long id, @Valid @RequestBody MedicineRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Medicine updated successfully", medicineService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MEDICINE_DELETE')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        medicineService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Medicine deleted successfully", null));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MEDICINE_READ')")
    public ResponseEntity<ApiResponse<MedicineResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Medicine retrieved", medicineService.getById(id)));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('MEDICINE_READ')")
    @Operation(summary = "Search/filter medicines with pagination")
    public ResponseEntity<ApiResponse<PageResponse<MedicineResponse>>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean lowStockOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<MedicineResponse> response =
                PageResponse.from(medicineService.search(keyword, categoryId, lowStockOnly, pageable));

        return ResponseEntity.ok(ApiResponse.success("Search results", response));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAuthority('MEDICINE_READ')")
    @Operation(summary = "Get all medicines below the low-stock threshold (< 10)")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getLowStockAlerts() {
        return ResponseEntity.ok(ApiResponse.success("Low stock medicines", medicineService.getLowStockAlerts()));
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAuthority('MEDICINE_DISPENSE') or hasAuthority('MEDICINE_UPDATE')")
    @Operation(summary = "Adjust stock (restock or dispense)")
    public ResponseEntity<ApiResponse<MedicineResponse>> adjustStock(
            @PathVariable Long id, @Valid @RequestBody StockAdjustmentRequest request) {
        MedicineResponse response = medicineService.adjustStock(id, request.getQuantityChange(), request.getReason());
        return ResponseEntity.ok(ApiResponse.success("Stock adjusted successfully", response));
    }
}