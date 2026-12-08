package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.response.LowStockMedicineResponse;
import com.hospital.hospital_management.dto.response.ReportSummaryResponse;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    ReportSummaryResponse getSummary(LocalDate from, LocalDate to);
    List<LowStockMedicineResponse> getLowStockMedicines();
    byte[] exportSummary(String type, LocalDate from, LocalDate to);
}