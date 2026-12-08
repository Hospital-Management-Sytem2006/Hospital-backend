package com.hospital.hospital_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class RoomResponse {
    private Long id;
    private String roomNumber;
    private String departmentName;
    private String roomType;
    private Integer capacity;
    private List<BedResponse> beds;
}