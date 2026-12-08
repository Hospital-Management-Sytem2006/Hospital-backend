package com.hospital.hospital_management.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SettingsResponse {
    private String hospitalName;
    private String hospitalPhone;
    private String hospitalAddress;
    private String hospitalEmail;
    private boolean emailNotif;
    private boolean lowStockNotif;
    private boolean appointmentNotif;
    private Integer lowStockThreshold;
    private String dateFormat;
}