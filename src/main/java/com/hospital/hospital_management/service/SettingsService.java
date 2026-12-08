package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.SettingsRequest;
import com.hospital.hospital_management.dto.response.SettingsResponse;

public interface SettingsService {
    SettingsResponse getSettings();
    SettingsResponse updateSettings(SettingsRequest request);
    SettingsResponse resetSettings();
}