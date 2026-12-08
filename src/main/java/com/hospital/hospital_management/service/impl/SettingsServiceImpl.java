package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.SettingsRequest;
import com.hospital.hospital_management.dto.response.SettingsResponse;
import com.hospital.hospital_management.entity.Settings;
import com.hospital.hospital_management.repository.SettingsRepository;
import com.hospital.hospital_management.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SettingsServiceImpl implements SettingsService {

    private final SettingsRepository settingsRepository;

    private Settings getOrCreate() {
        return settingsRepository.findById(1L)
                .orElseGet(() -> settingsRepository.save(
                        Settings.builder()
                                .hospitalName("HosPtal")
                                .build()));
    }

    @Override
    public SettingsResponse getSettings() {
        return toResponse(getOrCreate());
    }

    @Override
    public SettingsResponse updateSettings(SettingsRequest request) {
        Settings s = getOrCreate();

        if (request.getHospitalName() != null) s.setHospitalName(request.getHospitalName());
        if (request.getHospitalPhone() != null) s.setHospitalPhone(request.getHospitalPhone());
        if (request.getHospitalAddress() != null) s.setHospitalAddress(request.getHospitalAddress());
        if (request.getHospitalEmail() != null) s.setHospitalEmail(request.getHospitalEmail());
        if (request.getEmailNotif() != null) s.setEmailNotif(request.getEmailNotif());
        if (request.getLowStockNotif() != null) s.setLowStockNotif(request.getLowStockNotif());
        if (request.getAppointmentNotif() != null) s.setAppointmentNotif(request.getAppointmentNotif());
        if (request.getLowStockThreshold() != null) s.setLowStockThreshold(request.getLowStockThreshold());
        if (request.getDateFormat() != null) s.setDateFormat(request.getDateFormat());

        return toResponse(settingsRepository.save(s));
    }

    @Override
    public SettingsResponse resetSettings() {
        Settings s = getOrCreate();
        s.setHospitalPhone(null);
        s.setHospitalAddress(null);
        s.setEmailNotif(true);
        s.setLowStockNotif(true);
        s.setAppointmentNotif(true);
        s.setLowStockThreshold(10);
        s.setDateFormat("DD/MM/YYYY");
        return toResponse(settingsRepository.save(s));
    }

    private SettingsResponse toResponse(Settings s) {
        return SettingsResponse.builder()
                .hospitalName(s.getHospitalName())
                .hospitalPhone(s.getHospitalPhone())
                .hospitalAddress(s.getHospitalAddress())
                .hospitalEmail(s.getHospitalEmail())
                .emailNotif(s.isEmailNotif())
                .lowStockNotif(s.isLowStockNotif())
                .appointmentNotif(s.isAppointmentNotif())
                .lowStockThreshold(s.getLowStockThreshold())
                .dateFormat(s.getDateFormat())
                .build();
    }
}