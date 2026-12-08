package com.hospital.hospital_management.dto.request;

import com.hospital.hospital_management.enums.Gender;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DoctorRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotNull(message = "Gender is required")
    private Gender gender;

    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Department is required")
    private Long departmentId;

    private String specialty;
    private Integer experienceYears;
    private String image;
    private Boolean active;

    // Optional linked user account for portal login
    private String username;
    private String password;
}