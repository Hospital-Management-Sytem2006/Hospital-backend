package com.hospital.hospital_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class MedicineResponse {
    private Long id;
    private String name;
    private String categoryName;
    private Integer stock;
    private BigDecimal price;
    private LocalDate expiredDate;
    private String description;
    private boolean lowStock;
}