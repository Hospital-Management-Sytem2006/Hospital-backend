package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.response.ChartDataResponse;
import com.hospital.hospital_management.dto.response.DashboardSummaryResponse;
import com.hospital.hospital_management.service.DashboardService;
import com.hospital.hospital_management.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Summary statistics and Chart.js-ready datasets")
@PreAuthorize("hasAuthority('DASHBOARD_VIEW')")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "Get key summary metrics (today's patients, revenue, appointments, beds, etc.)")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success("Summary retrieved", dashboardService.getSummary()));
    }

    @GetMapping("/charts/appointments")
    @Operation(summary = "Appointments per day for the last N days (default 7)")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getAppointmentsChart(
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(ApiResponse.success("Chart data retrieved",
                dashboardService.getAppointmentsChart(days)));
    }

    

    @GetMapping("/charts/doctors-by-department")
    @Operation(summary = "Doctor count per department")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getDoctorsByDepartmentChart() {
        return ResponseEntity.ok(ApiResponse.success("Chart data retrieved",
                dashboardService.getDoctorsByDepartmentChart()));
    }

    @GetMapping("/charts/medicine-stock")
    @Operation(summary = "Current stock levels per medicine")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getMedicineStockChart() {
        return ResponseEntity.ok(ApiResponse.success("Chart data retrieved",
                dashboardService.getMedicineStockChart()));
    }
    @GetMapping("/bed-occupancy-chart")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getBedOccupancyChart() {
        return ResponseEntity.ok(
                ApiResponse.success("Bed occupancy chart retrieved", dashboardService.getBedOccupancyChart())
        );
    }

    @GetMapping("/revenue-chart")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getRevenueChart(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(
                ApiResponse.success("Revenue chart retrieved", dashboardService.getRevenueChart(days))
        );
    }
   
}
