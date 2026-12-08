package com.hospital.hospital_management.dto.request;

import com.hospital.hospital_management.enums.BloodGroup;
import com.hospital.hospital_management.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PatientUpdateRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private BloodGroup bloodGroup;
    private String address;

    @NotBlank(message = "Phone is required")
    private String phone;

    private String emergencyContact;
    private String allergies;
    private String insuranceProvider;
    private String insuranceNumber;
}