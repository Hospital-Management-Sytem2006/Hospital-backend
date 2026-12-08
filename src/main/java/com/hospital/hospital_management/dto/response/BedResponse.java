package com.hospital.hospital_management.dto.response;

import com.hospital.hospital_management.enums.BedStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class BedResponse {
    private Long id;
    private String bedNumber;
    private BedStatus status;
}