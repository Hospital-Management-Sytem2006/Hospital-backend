package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.response.LowStockMedicineResponse;
import com.hospital.hospital_management.dto.response.ReportSummaryResponse;
import com.hospital.hospital_management.repository.*;
import com.hospital.hospital_management.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final AdmissionRepository admissionRepository;
    private final PaymentRepository paymentRepository;
    private final MedicineRepository medicineRepository;

    private static final int LOW_STOCK_THRESHOLD = 10;

    @Override
    public ReportSummaryResponse getSummary(LocalDate from, LocalDate to) {
        LocalDateTime start = (from != null ? from : LocalDate.now().minusDays(30)).atStartOfDay();
        LocalDateTime end = (to != null ? to : LocalDate.now()).plusDays(1).atStartOfDay();

        long newPatients = patientRepository.countByCreatedAtBetween(start, end);
        long appointments = appointmentRepository.countByAppointmentDateBetween(start, end);
        long admissions = admissionRepository.countByAdmissionDateBetween(start, end);
        BigDecimal revenue = paymentRepository.sumAmountByPaymentDateBetween(start, end);

        List<ReportSummaryResponse.TrendPoint> revenueTrend =
                paymentRepository.findAll().stream()
                        .filter(p -> p.getPaymentDate() != null
                                && !p.getPaymentDate().isBefore(start)
                                && p.getPaymentDate().isBefore(end))
                        .collect(java.util.stream.Collectors.groupingBy(
                                p -> p.getPaymentDate().format(DateTimeFormatter.ofPattern("MMM dd")),
                                java.util.LinkedHashMap::new,
                                java.util.stream.Collectors.reducing(BigDecimal.ZERO, com.hospital.hospital_management.entity.Payment::getAmount, BigDecimal::add)))
                        .entrySet().stream()
                        .map(e -> ReportSummaryResponse.TrendPoint.builder().label(e.getKey()).value(e.getValue()).build())
                        .toList();

        List<ReportSummaryResponse.TrendPoint> byDept =
                appointmentRepository.findAll().stream()
                        .filter(a -> a.getAppointmentDate() != null
                                && !a.getAppointmentDate().isBefore(start)
                                && a.getAppointmentDate().isBefore(end)
                                && a.getDepartment() != null)
                        .collect(java.util.stream.Collectors.groupingBy(a -> a.getDepartment().getName(),
                                java.util.stream.Collectors.counting()))
                        .entrySet().stream()
                        .map(e -> ReportSummaryResponse.TrendPoint.builder()
                                .label(e.getKey())
                                .value(BigDecimal.valueOf(e.getValue()))
                                .build())
                        .toList();

        return ReportSummaryResponse.builder()
                .newPatients(newPatients)
                .appointments(appointments)
                .admissions(admissions)
                .revenue(revenue != null ? revenue : BigDecimal.ZERO)
                .revenueTrend(revenueTrend)
                .appointmentsByDepartment(byDept)
                .build();
    }

    @Override
    public List<LowStockMedicineResponse> getLowStockMedicines() {
        return medicineRepository.findByStockLessThan(LOW_STOCK_THRESHOLD).stream()
                .map(m -> LowStockMedicineResponse.builder()
                        .id(m.getId())
                        .name(m.getName())
                        .categoryName(m.getCategory() != null ? m.getCategory().getName() : null)
                        .stock(m.getStock())
                        .build())
                .toList();
    }

    @Override
    public byte[] exportSummary(String type, LocalDate from, LocalDate to) {
        // Phase 8 TODO: wire up real PDF (iText/OpenPDF) or Excel (Apache POI) generation
        String content = "Report export placeholder for type=" + type + " from=" + from + " to=" + to;
        return content.getBytes();
    }
}