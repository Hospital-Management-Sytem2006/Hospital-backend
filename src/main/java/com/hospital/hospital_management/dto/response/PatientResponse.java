package com.hospital.hospital_management.dto.response;

import com.hospital.hospital_management.enums.BloodGroup;
import com.hospital.hospital_management.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class PatientResponse {
    private Long id;
    private String fullName;
    private Gender gender;
    private LocalDate dateOfBirth;
    private BloodGroup bloodGroup;
    private String address;
    private String phone;
    private String emergencyContact;
    private String allergies;
    private String insuranceProvider;
    private String insuranceNumber;
    private boolean hasPortalAccount;
}