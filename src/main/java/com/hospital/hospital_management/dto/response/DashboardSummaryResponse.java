package com.hospital.hospital_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse implements Serializable {

    private static final long serialVersionUID = 1L;
    private long todayPatients;
    private long todayAppointments;
    private BigDecimal todayRevenue;
    private BigDecimal monthRevenue;
    private long totalDoctors;
    private long totalPatients;
    private long activeAdmissions;
    private Map<String, Long> bedAvailability;
    private long lowStockMedicineCount;
    private long pendingLabRequests;
}