package com.hospital.hospital_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class LaboratoryResultResponse {
    private Long id;
    private String resultDetails;
    private String resultFileUrl;
    private String uploadedByName;
    private LocalDateTime resultDate;
}