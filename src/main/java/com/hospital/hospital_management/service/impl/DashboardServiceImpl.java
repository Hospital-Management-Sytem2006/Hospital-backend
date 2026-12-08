package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.response.ChartDataResponse;
import com.hospital.hospital_management.dto.response.DashboardSummaryResponse;
import com.hospital.hospital_management.enums.BedStatus;
import com.hospital.hospital_management.repository.*;
import com.hospital.hospital_management.service.DashboardService;
import com.hospital.hospital_management.config.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final PatientRepository patientRepository;

    private final AppointmentRepository appointmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AdmissionRepository admissionRepository;
    private final BedRepository bedRepository;
    private final MedicineRepository medicineRepository;
    private final LaboratoryRepository laboratoryRepository;
    

    private static final int LOW_STOCK_THRESHOLD = 100;

    @Override
    @Cacheable(cacheNames = CacheConfig.DASHBOARD_SUMMARY, key = "'summary'")
    public DashboardSummaryResponse getSummary() {
         System.out.println(">>> ENTER SUMMARY");
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
        LocalDateTime monthEnd = LocalDateTime.now();

        Map<String, Long> bedAvailability = new HashMap<>();
        for (BedStatus status : BedStatus.values()) {
            bedAvailability.put(status.name(), bedRepository.countByStatus(status));
        }

        BigDecimal todayRevenue = invoiceRepository.sumRevenueBetween(todayStart, todayEnd);
        BigDecimal monthRevenue = invoiceRepository.sumRevenueBetween(monthStart, monthEnd);
        
        return DashboardSummaryResponse.builder()
        
                .todayPatients(patientRepository.countTodayRegistered())
                .todayAppointments(appointmentRepository.countTodayAppointments())
                .todayRevenue(todayRevenue != null ? todayRevenue : BigDecimal.ZERO)
                .monthRevenue(monthRevenue != null ? monthRevenue : BigDecimal.ZERO)
                .totalDoctors(doctorRepository.count())
                .totalPatients(patientRepository.count())
                .activeAdmissions(admissionRepository.findByStatus(
                        com.hospital.hospital_management.enums.AdmissionStatus.ADMITTED).size())
                .bedAvailability(bedAvailability)
                .lowStockMedicineCount(medicineRepository.findLowStock(LOW_STOCK_THRESHOLD).size())
                .pendingLabRequests(laboratoryRepository.findByStatus(
                        com.hospital.hospital_management.enums.LabTestStatus.REQUESTED).size())
                .build();
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.DASHBOARD_CHARTS, key = "'appointments-' + #days")
    public ChartDataResponse getAppointmentsChart(int days) {
        LocalDateTime start = LocalDateTime.of(LocalDate.now().minusDays(days - 1L), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        List<Object[]> results = appointmentRepository.countAppointmentsGroupedByDate(start, end);
        return buildChartFromDateGroupedResults(results, days);
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.DASHBOARD_CHARTS, key = "'revenue-' + #days")
    public ChartDataResponse getRevenueChart(int days) {
        LocalDateTime start = LocalDateTime.of(LocalDate.now().minusDays(days - 1L), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        List<Object[]> results = invoiceRepository.sumRevenueGroupedByDate(start, end);
        return buildChartFromDateGroupedResults(results, days);
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.DASHBOARD_CHARTS, key = "'doctors-by-dept'")
    public ChartDataResponse getDoctorsByDepartmentChart() {
        List<Object[]> raw = departmentRepository.findAll().stream()
                .map(dept -> new Object[]{
                        dept.getName(),
                        (long) doctorRepository.findByDepartmentId(dept.getId()).size()
                })
                .toList();

        List<String> labels = new ArrayList<>();
        List<Number> data = new ArrayList<>();
        for (Object[] row : raw) {
            labels.add((String) row[0]);
            data.add((Long) row[1]);
        }

        return ChartDataResponse.builder().labels(labels).data(data).build();
    }

    @Override
    public ChartDataResponse getMedicineStockChart() {
        List<com.hospital.hospital_management.entity.Medicine> medicines = medicineRepository.findAll();

        List<String> labels = new ArrayList<>();
        List<Number> data = new ArrayList<>();
        for (var medicine : medicines) {
            labels.add(medicine.getName());
            data.add(medicine.getStock());
        }

        return ChartDataResponse.builder().labels(labels).data(data).build();
    }

    /**
     * Fills in zero-value days for dates with no data, ensuring a continuous
     * date-axis for the chart (avoids gaps when a day has no appointments/revenue).
     */
    private ChartDataResponse buildChartFromDateGroupedResults(List<Object[]> results, int days) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        Map<LocalDate, Number> resultMap = new HashMap<>();
        for (Object[] row : results) {
            LocalDate date = ((java.sql.Date) row[0]).toLocalDate();
            Number value = (Number) row[1];
            resultMap.put(date, value);
        }

        List<String> labels = new ArrayList<>();
        List<Number> data = new ArrayList<>();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            labels.add(date.format(formatter));
            data.add(resultMap.getOrDefault(date, 0));
        }

        return ChartDataResponse.builder().labels(labels).data(data).build();
    }

    @Override
    public ChartDataResponse getBedOccupancyChart() {
        List<Object[]> rows = bedRepository.countGroupByStatus();

        List<String> labels = rows.stream()
            .map(r -> r[0].toString())
            .toList();

        List<Number> data = rows.stream()
            .map(r -> (Number) r[1])
            .toList();

        return ChartDataResponse.builder().labels(labels).data(data).build();
    }
}