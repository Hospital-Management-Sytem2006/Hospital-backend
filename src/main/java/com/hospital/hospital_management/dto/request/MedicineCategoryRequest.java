package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicineCategoryRequest {

    @NotBlank(message = "Category name is required")
    private String name;

    private String description;
}