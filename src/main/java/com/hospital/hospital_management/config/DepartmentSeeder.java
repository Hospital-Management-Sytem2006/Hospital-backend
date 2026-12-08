package com.hospital.hospital_management.config;

import com.hospital.hospital_management.entity.Department;
import com.hospital.hospital_management.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Order(2)   // runs AFTER DataInitializer (roles/admin must exist first)
@RequiredArgsConstructor
public class DepartmentSeeder implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;

    private static final List<String> DEFAULT_DEPARTMENTS = List.of(
            "Cardiology", "Neurology", "ICU", "Emergency",
            "Pediatrics", "Orthopedics", "General Medicine", "Radiology"
    );

    @Override
    public void run(String... args) {
        for (String name : DEFAULT_DEPARTMENTS) {
            if (!departmentRepository.existsByNameIgnoreCase(name)) {
                Department department = Department.builder()
                        .name(name)
                        .description(name + " Department")
                        .active(true)
                        .build();
                departmentRepository.save(department);
            }
        }
        log.info("Departments seeded: {} total", departmentRepository.count());
    }
}