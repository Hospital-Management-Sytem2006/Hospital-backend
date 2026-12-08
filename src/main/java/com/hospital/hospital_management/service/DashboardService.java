package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.response.ChartDataResponse;
import com.hospital.hospital_management.dto.response.DashboardSummaryResponse;

public interface DashboardService {

    DashboardSummaryResponse getSummary();

    ChartDataResponse getAppointmentsChart(int days);

    ChartDataResponse getRevenueChart(int days);

    ChartDataResponse getDoctorsByDepartmentChart();

    ChartDataResponse getMedicineStockChart();

    ChartDataResponse getBedOccupancyChart();
}