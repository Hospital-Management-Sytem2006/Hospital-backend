package com.hospital.hospital_management.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ReportSummaryResponse {
    private long newPatients;
    private long appointments;
    private long admissions;
    private BigDecimal revenue;
    private List<TrendPoint> revenueTrend;
    private List<TrendPoint> appointmentsByDepartment;

    @Data
    @Builder
    public static class TrendPoint {
        private String label;
        private BigDecimal value;
    }
}