package com.hospital.hospital_management.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LowStockMedicineResponse {
    private Long id;
    private String name;
    private String categoryName;
    private Integer stock;
}