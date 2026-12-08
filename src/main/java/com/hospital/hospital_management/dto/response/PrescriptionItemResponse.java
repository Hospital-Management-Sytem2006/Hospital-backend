package com.hospital.hospital_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class PrescriptionItemResponse {
    private Long id;
    private Long medicineId;
    private String medicineName;
    private String dose;
    private String frequency;
    private String duration;
    private Integer quantity;
}