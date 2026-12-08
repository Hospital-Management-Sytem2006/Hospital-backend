package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.response.LowStockMedicineResponse;
import com.hospital.hospital_management.dto.response.ReportSummaryResponse;
import com.hospital.hospital_management.service.ReportService;
import com.hospital.hospital_management.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ReportSummaryResponse> getSummary(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        return ApiResponse.success("Report summary", reportService.getSummary(from, to));
    }

    @GetMapping("/low-stock-medicines")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<LowStockMedicineResponse>> lowStock() {
        return ApiResponse.success("Low stock medicines", reportService.getLowStockMedicines());
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> export(
            @RequestParam String type,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        byte[] data = reportService.exportSummary(type, from, to);
        String filename = "report." + ("excel".equals(type) ? "xlsx" : "pdf");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}