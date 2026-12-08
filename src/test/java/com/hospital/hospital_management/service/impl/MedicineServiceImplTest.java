package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.response.MedicineResponse;
import com.hospital.hospital_management.entity.Medicine;
import com.hospital.hospital_management.entity.MedicineCategory;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.InsufficientStockException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.MedicineMapper;
import com.hospital.hospital_management.repository.MedicineCategoryRepository;
import com.hospital.hospital_management.repository.MedicineRepository;
import com.hospital.hospital_management.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicineServiceImplTest {

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private MedicineCategoryRepository medicineCategoryRepository;

    @Mock
    private MedicineMapper medicineMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private MedicineServiceImpl medicineService;

    private Medicine medicine;

    @BeforeEach
    void setUp() {
        MedicineCategory category = MedicineCategory.builder().name("Antibiotics").build();
        category.setId(1L);

        medicine = Medicine.builder()
                .name("Amoxicillin")
                .category(category)
                .stock(20)
                .price(BigDecimal.valueOf(5.50))
                .build();
        medicine.setId(1L);
    }

    @Test
    void adjustStock_shouldIncreaseStock_whenRestocking() {
        when(medicineRepository.findById(1L)).thenReturn(Optional.of(medicine));
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));
        when(medicineMapper.toResponse(any(Medicine.class))).thenReturn(
                MedicineResponse.builder().id(1L).stock(50).build());

        MedicineResponse result = medicineService.adjustStock(1L, 30, "Restock from supplier");

        assertThat(result.getStock()).isEqualTo(50);
        assertThat(medicine.getStock()).isEqualTo(50);
    }

    @Test
    void adjustStock_shouldDecreaseStock_whenDispensing() {
        when(medicineRepository.findById(1L)).thenReturn(Optional.of(medicine));
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));
        when(medicineMapper.toResponse(any(Medicine.class))).thenReturn(
                MedicineResponse.builder().id(1L).stock(15).build());

        MedicineResponse result = medicineService.adjustStock(1L, -5, "Dispensed to patient");

        assertThat(result.getStock()).isEqualTo(15);
    }

    @Test
    void adjustStock_shouldThrowInsufficientStockException_whenResultingStockNegative() {
        when(medicineRepository.findById(1L)).thenReturn(Optional.of(medicine));

        assertThatThrownBy(() -> medicineService.adjustStock(1L, -25, "Dispensed to patient"))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");

        verify(medicineRepository, never()).save(any());
    }

    @Test
    void adjustStock_shouldThrowBadRequestException_whenQuantityChangeIsZero() {
        when(medicineRepository.findById(1L)).thenReturn(Optional.of(medicine));

        assertThatThrownBy(() -> medicineService.adjustStock(1L, 0, "No-op"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("cannot be zero");
    }

    @Test
    void adjustStock_shouldTriggerLowStockNotification_whenStockFallsBelowThreshold() {
        medicine.setStock(15);   // will become 8 after -7 (< 10 threshold)

        when(medicineRepository.findById(1L)).thenReturn(Optional.of(medicine));
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));
        when(medicineMapper.toResponse(any(Medicine.class))).thenReturn(
                MedicineResponse.builder().id(1L).stock(8).build());

        medicineService.adjustStock(1L, -7, "Dispensed to patient");

        verify(notificationService).notifyLowStock(eq(1L), eq("Amoxicillin"), eq(8));
    }

    @Test
    void adjustStock_shouldNotTriggerLowStockNotification_whenStockStaysAboveThreshold() {
        medicine.setStock(20);   // will become 15 after -5 (>= 10 threshold)

        when(medicineRepository.findById(1L)).thenReturn(Optional.of(medicine));
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));
        when(medicineMapper.toResponse(any(Medicine.class))).thenReturn(
                MedicineResponse.builder().id(1L).stock(15).build());

        medicineService.adjustStock(1L, -5, "Dispensed to patient");

        verify(notificationService, never()).notifyLowStock(any(), any(), any());
    }

    @Test
    void adjustStock_shouldThrowResourceNotFoundException_whenMedicineNotFound() {
        when(medicineRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> medicineService.adjustStock(99L, 10, "Restock"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static Long eq(Long value) { return org.mockito.ArgumentMatchers.eq(value); }
    private static String eq(String value) { return org.mockito.ArgumentMatchers.eq(value); }
    private static Integer eq(Integer value) { return org.mockito.ArgumentMatchers.eq(value); }
}