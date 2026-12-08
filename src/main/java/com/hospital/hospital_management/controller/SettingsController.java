package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.SettingsRequest;
import com.hospital.hospital_management.dto.response.SettingsResponse;
import com.hospital.hospital_management.service.SettingsService;
import com.hospital.hospital_management.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<SettingsResponse> getSettings() {
        return ApiResponse.success("Settings retrieved", settingsService.getSettings());
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<SettingsResponse> updateSettings(@RequestBody SettingsRequest request) {
        return ApiResponse.success("Settings updated", settingsService.updateSettings(request));
    }

    @PostMapping("/reset")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<SettingsResponse> resetSettings() {
        return ApiResponse.success("Settings reset to default", settingsService.resetSettings());
    }
}