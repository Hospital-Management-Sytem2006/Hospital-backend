package com.hospital.hospital_management.dto.request;

import lombok.Data;

@Data
public class SettingsRequest {
    private String hospitalName;
    private String hospitalPhone;
    private String hospitalAddress;
    private String hospitalEmail;
    private Boolean emailNotif;
    private Boolean lowStockNotif;
    private Boolean appointmentNotif;
    private Integer lowStockThreshold;
    private String dateFormat;
}