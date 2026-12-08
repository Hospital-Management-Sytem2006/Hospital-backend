package com.hospital.hospital_management.repository;

import com.hospital.hospital_management.entity.Settings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettingsRepository extends JpaRepository<Settings, Long> {
}