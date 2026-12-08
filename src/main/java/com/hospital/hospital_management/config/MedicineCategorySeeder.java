package com.hospital.hospital_management.config;

import com.hospital.hospital_management.entity.MedicineCategory;
import com.hospital.hospital_management.repository.MedicineCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Order(3)
@RequiredArgsConstructor
public class MedicineCategorySeeder implements CommandLineRunner {

    private final MedicineCategoryRepository medicineCategoryRepository;

    private static final List<String> DEFAULT_CATEGORIES = List.of(
            "Antibiotics", "Painkillers", "Antipyretics", "Antihistamines",
            "Vitamins & Supplements", "Cardiovascular", "Respiratory", "Gastrointestinal"
    );

    @Override
    public void run(String... args) {
        for (String name : DEFAULT_CATEGORIES) {
            if (!medicineCategoryRepository.existsByNameIgnoreCase(name)) {
                MedicineCategory category = MedicineCategory.builder()
                        .name(name)
                        .description(name + " category")
                        .build();
                medicineCategoryRepository.save(category);
            }
        }
        log.info("Medicine categories seeded: {} total", medicineCategoryRepository.count());
    }
}