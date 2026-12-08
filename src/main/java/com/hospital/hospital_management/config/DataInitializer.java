package com.hospital.hospital_management.config;

import com.hospital.hospital_management.entity.Permission;
import com.hospital.hospital_management.entity.Role;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.RoleName;
import com.hospital.hospital_management.repository.PermissionRepository;
import com.hospital.hospital_management.repository.RoleRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.config.AppProperties;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final AppProperties appProperties;
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Starting data initialization...");
        seedPermissions();
        seedRoles();
        seedDefaultAdmin();
        log.info("Data initialization completed.");
    }

    // ---------------------------------------------------------
    // 1. PERMISSIONS
    // ---------------------------------------------------------
    private void seedPermissions() {
        List<String> permissionNames = List.of(
                // User & Access Management
                "USER_CREATE", "USER_READ", "USER_UPDATE", "USER_DELETE",
                "ROLE_MANAGE",
                // Department
                "DEPARTMENT_CREATE", "DEPARTMENT_READ", "DEPARTMENT_UPDATE", "DEPARTMENT_DELETE",
                // Doctor
                "DOCTOR_CREATE", "DOCTOR_READ", "DOCTOR_UPDATE", "DOCTOR_DELETE",
                // Patient
                "PATIENT_CREATE", "PATIENT_READ", "PATIENT_UPDATE", "PATIENT_DELETE",
                // Appointment
                "APPOINTMENT_CREATE", "APPOINTMENT_READ", "APPOINTMENT_UPDATE", "APPOINTMENT_DELETE",
                // Medical Record
                "MEDICAL_RECORD_CREATE", "MEDICAL_RECORD_READ", "MEDICAL_RECORD_UPDATE",
                // Prescription
                "PRESCRIPTION_CREATE", "PRESCRIPTION_READ",
                // Medicine / Pharmacy
                "MEDICINE_CREATE", "MEDICINE_READ", "MEDICINE_UPDATE", "MEDICINE_DELETE", "MEDICINE_DISPENSE",
                // Laboratory
                "LAB_REQUEST_CREATE", "LAB_REQUEST_READ", "LAB_RESULT_UPLOAD",
                // Room / Bed / Admission
                "ROOM_MANAGE", "BED_MANAGE", "ADMISSION_MANAGE",
                // Billing
                "INVOICE_CREATE", "INVOICE_READ", "PAYMENT_CREATE",
                // Reports & Dashboard
                "REPORT_VIEW", "REPORT_EXPORT", "DASHBOARD_VIEW",
                // Audit
                "AUDIT_LOG_VIEW",
                // Settings
                "SETTINGS_MANAGE"
        );

        for (String name : permissionNames) {
            if (!permissionRepository.findByName(name).isPresent()) {
                Permission permission = Permission.builder()
                        .name(name)
                        .description(generateDescription(name))
                        .build();
                permissionRepository.save(permission);
            }
        }
        log.info("Permissions seeded: {} total", permissionRepository.count());
    }

    private String generateDescription(String permissionName) {
        return "Permission to " + permissionName.toLowerCase().replace("_", " ");
    }

    // ---------------------------------------------------------
    // 2. ROLES (+ assign relevant permissions)
    // ---------------------------------------------------------
    private void seedRoles() {
        for (RoleName roleName : RoleName.values()) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = Role.builder()
                        .name(roleName)
                        .description(defaultRoleDescription(roleName))
                        .permissions(new HashSet<>(getPermissionsForRole(roleName)))
                        .build();
                roleRepository.save(role);
            }
        }
        log.info("Roles seeded: {} total", roleRepository.count());
    }

    private String defaultRoleDescription(RoleName roleName) {
        return switch (roleName) {
            case ADMIN -> "Full system administrator access";
            case DOCTOR -> "Doctor — clinical diagnosis and treatment";
            case NURSE -> "Nurse — patient care and vitals";
            case RECEPTIONIST -> "Front-desk registration and appointment booking";
            case PHARMACIST -> "Pharmacy — medicine dispensing and stock";
            case LAB_STAFF -> "Laboratory technician — test processing";
            case ACCOUNTANT -> "Billing and financial reporting";
            case PATIENT -> "Patient self-service portal access";
        };
    }

    private Set<Permission> getPermissionsForRole(RoleName roleName) {
        Set<String> names = switch (roleName) {
            case ADMIN -> new HashSet<>(allPermissionNames());

            case RECEPTIONIST -> Set.of(
                    "PATIENT_CREATE", "PATIENT_READ", "PATIENT_UPDATE",
                    "APPOINTMENT_CREATE", "APPOINTMENT_READ", "APPOINTMENT_UPDATE", "APPOINTMENT_DELETE",
                    "DOCTOR_READ", "DEPARTMENT_READ"
            );

            case DOCTOR -> Set.of(
                    "APPOINTMENT_READ", "APPOINTMENT_UPDATE",
                    "PATIENT_READ",
                    "MEDICAL_RECORD_CREATE", "MEDICAL_RECORD_READ", "MEDICAL_RECORD_UPDATE",
                    "PRESCRIPTION_CREATE", "PRESCRIPTION_READ",
                    "LAB_REQUEST_CREATE", "LAB_REQUEST_READ"
            );

            case NURSE -> Set.of(
                    "PATIENT_READ",
                    "MEDICAL_RECORD_READ", "MEDICAL_RECORD_UPDATE",
                    "ADMISSION_MANAGE", "BED_MANAGE"
            );

            case PHARMACIST -> Set.of(
                    "MEDICINE_CREATE", "MEDICINE_READ", "MEDICINE_UPDATE", "MEDICINE_DELETE",
                    "MEDICINE_DISPENSE", "PRESCRIPTION_READ"
            );

            case LAB_STAFF -> Set.of(
                    "LAB_REQUEST_READ", "LAB_RESULT_UPLOAD"
            );

            case ACCOUNTANT -> Set.of(
                    "INVOICE_CREATE", "INVOICE_READ", "PAYMENT_CREATE",
                    "REPORT_VIEW", "REPORT_EXPORT"
            );

            case PATIENT -> Set.of(
                    "APPOINTMENT_READ",
                    "MEDICAL_RECORD_READ",
                    "PRESCRIPTION_READ",
                    "INVOICE_READ"
            );
        };

        List<Permission> permissions = new ArrayList<>();
        for (String name : names) {
            permissionRepository.findByName(name).ifPresent(permissions::add);
        }
        return new HashSet<>(permissions);
    }

    private List<String> allPermissionNames() {
        List<Permission> all = permissionRepository.findAll();
        return all.stream().map(Permission::getName).toList();
    }

    // Replace the seedDefaultAdmin() method with this version:

    private void seedDefaultAdmin() {
        String adminUsername = appProperties.getAdmin().getDefaultUsername();
        String adminEmail = appProperties.getAdmin().getDefaultEmail();
        String adminPassword = appProperties.getAdmin().getDefaultPassword();

        if (userRepository.existsByUsername(adminUsername)) {
            log.info("Default admin already exists — skipping.");
            return;
        }

        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseThrow(() -> new IllegalStateException("ADMIN role not found — seeding failed"));

        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);

        User admin = User.builder()
                .username(adminUsername)
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .fullName("System Administrator")
                .phone("000000000")
                .enabled(true)
                .emailVerified(true)
                .mustChangePassword(true)   // force change on first login — see PART B
                .roles(roles)
                .build();

        userRepository.save(admin);

        log.info("=================================================");
        log.info(" Default Admin Created:");
        log.info(" Username: {}", adminUsername);
        log.info(" Email:    {}", adminEmail);
        log.info(" Password: (set via ADMIN_PASSWORD env variable)");
        log.info(" NOTE: Admin must change password on first login.");
        log.info("=================================================");
    }
}