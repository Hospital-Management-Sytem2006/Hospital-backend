package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockAdjustmentRequest {

    @NotNull(message = "Quantity change is required")
    private Integer quantityChange;   // positive = restock, negative = deduct

    @NotBlank(message = "Reason is required")
    private String reason;            // e.g. "Restock from supplier", "Dispensed to patient"
}