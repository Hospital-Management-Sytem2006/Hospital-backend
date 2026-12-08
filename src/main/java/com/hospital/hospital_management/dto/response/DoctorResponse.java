package com.hospital.hospital_management.dto.response;

import com.hospital.hospital_management.enums.Gender;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class DoctorResponse {
    private Long id;
    private String fullName;
    private Gender gender;
    private String phone;
    private String email;
    private DepartmentResponse department;
    private String specialty;
    private Integer experienceYears;
    private String image;
    private boolean active;
}